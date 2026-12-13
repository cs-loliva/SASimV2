package sasimv2.engine;

import sasimv2.model.Application;
import sasimv2.model.ApplicationStatus;
import sasimv2.model.IncomingApplication;
import sasimv2.model.Scholar;
import sasimv2.model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/*
will collect data of one run in three layers via a small medallion architecture
*/

public class DataRecorder {
    public static final String EVENTS_HEADER = "seed, scenario, date, event, student_id, detail";

    public static final String APPLICATIONS_HEADER =
            "seed, scenario, student_id, type, need_level, qpi_at_application, documents_complete, passed_exam, eligible, status, promoted";

    public static final String SEMESTERS_HEADER =
            "seed, scenario, semester, student_id, type, need_level, office, referred_on, placed_on, placement_delay_days, hours, qpi_end, outcome";
    
   private long seed;
   private String scenario;
   private boolean keepEvents;
   
   //row of each layer, 1 string per csv line
    private ArrayList<String> events = new ArrayList<String>();
    private ArrayList<String> applications = new ArrayList<String>();
    private ArrayList<String> semesters = new ArrayList<String>();
    private ArrayList<Application> allApplications = new ArrayList<Application>();

    //running total for gold layer metrics
    private int placements = 0;
    private int mismatches = 0;
    private int noOffice = 0;
    private long delaySum = 0;
    private double slotSum = 0;
    private int slotSamples = 0;
    private int scholarSemesters = 0;
    private int renewed = 0;
    private int lowHours = 0;
    private int lowGrades = 0;
    private int neverPlaced = 0;
    private double hoursSum = 0;
    private int placedSemesters = 0;

    public DataRecorder(long seed, String scenario, boolean keepEvents) {
        this.seed = seed;
        this.scenario = scenario;
        this.keepEvents = keepEvents;
    }

    //medallion layers
    //BRONZE (raw)
    public void event(LocalDate date, String what, String studentId, String detail) {
        if (keepEvents) {
            events.add(seed + "," + scenario + "," + date + "," + what + "," + studentId + "," + detail);
        }
    }

    //SILVER (processed)
    public void scholarSemester(String semester, Scholar s, String outcome) {
        Student st = s.getStudent();

        String delay = "";
        if (s.getPlacedOn() != null && s.getReferredOn() != null) {
            long days = s.getPlacedOn().toEpochDay() - s.getReferredOn().toEpochDay();
            delay = String.valueOf(days);
        }

        String type = "CONTINUING";
        if (st.isIncoming()) {
            type = "INCOMING";
        }

        String officeName = "";
        if (s.getOffice() != null) {
            officeName = s.getOffice().getName();
        }

        String row = seed + "," + scenario + "," + semester + "," + st.getId() + ","
                + type + "," + st.getNeedLevel() + "," + officeName + ","
                + dateText(s.getReferredOn()) + "," + dateText(s.getPlacedOn()) + "," + delay + ","
                + String.format("%.1f", s.getHoursThisSemester()) + ","
                + String.format("%.2f", st.getQpi()) + "," + outcome;
        semesters.add(row);

        scholarSemesters++;
        if (outcome.equals("RENEWED")) {
            renewed++;
        } else if (outcome.equals("LOW_HOURS")) {
            lowHours++;
        } else if (outcome.equals("LOW_GRADES")) {
            lowGrades++;
        } else {
            neverPlaced++;
        }

        if (s.getPlacedOn() != null) {
            hoursSum += s.getHoursThisSemester();
            placedSemesters++;
        }
    }

    //call this at end of run when all application has final status
    public void finish(ArrayList<Application> all, ArrayList<Application> promotedList) {
        for (Application a : all) {
            Student st = a.getApplicant();

            String exam = "";
            if (a instanceof IncomingApplication) {
                IncomingApplication incoming = (IncomingApplication) a;
                exam = String.valueOf(incoming.hasPassedExam());
            }

            boolean eligible = isEligibleStatus(a.getStatus());

            String row = seed + "," + scenario + "," + st.getId() + "," + a.type() + ","
                    + st.getNeedLevel() + "," + String.format("%.2f", a.getQpiAtSubmission()) + ","
                    + a.isDocumentsComplete() + "," + exam + "," + eligible + ","
                    + a.getStatus().name() + "," + promotedList.contains(a);
            applications.add(row);
        }
        allApplications = all;
    }

    //counters herefor metrics
    public void placed(long delayDays) {
        placements++;
        delaySum += delayDays;
    }

    public void mismatch() {
        mismatches++;
    }

    public void noOffice() {
        noOffice++;
    }

    public void slotSample(int active, int slots) {
        slotSum += (double) active / slots;
        slotSamples++;
    }

    //GOLD (information)
    public LinkedHashMap<String, Double> summary() {
        int apps = allApplications.size();
        int eligible = 0;
        int approved = 0;
        int needSum = 0;
        int incomingApproved = 0;

        for (Application a : allApplications) {
            if (isEligibleStatus(a.getStatus())) {
                eligible++;
            }
            if (a.getStatus() == ApplicationStatus.APPROVED) {
                approved++;
                needSum += a.getApplicant().getNeedLevel();
                if (a.getApplicant().isIncoming()) {
                    incomingApproved++;
                }
            }
        }

        LinkedHashMap<String, Double> m = new LinkedHashMap<String, Double>();
        m.put("applications", (double) apps);
        m.put("eligible_pct", percent(eligible, apps));
        m.put("approved", (double) approved);
        m.put("approved_mean_need", average(needSum, approved));
        m.put("approved_incoming_pct", percent(incomingApproved, approved));
        m.put("placement_delay_days", average(delaySum, placements));
        m.put("mismatches_per_placement", average(mismatches, placements));
        m.put("hours_per_placed_semester", average(hoursSum, placedSemesters));
        m.put("renewal_pct", percent(renewed, scholarSemesters));
        m.put("low_hours_pct", percent(lowHours, scholarSemesters));
        m.put("low_grades_pct", percent(lowGrades, scholarSemesters));
        m.put("never_placed_pct", percent(neverPlaced, scholarSemesters));
        if (slotSamples == 0) {
            m.put("slot_utilization_pct", 0.0);
        } else {
            m.put("slot_utilization_pct", 100.0 * slotSum / slotSamples);
        }
        return m;
    }

    //helpers here for gold
    private static boolean isEligibleStatus(ApplicationStatus status) {
        return status != ApplicationStatus.NOT_QUALIFIED && status != ApplicationStatus.SUBMITTED;
    }

    private static double percent(int part, int whole) {
        if (whole == 0) {
            return 0;
        }
        return 100.0 * part / whole;
    }

    private static double average(double total, int count) {
        if (count == 0) {
            return 0;
        }
        return total / count;
    }

    private static String dateText(LocalDate d) {
        if (d == null) {
            return "";
        }
        return d.toString();
    }

    public ArrayList<String> getEvents() { 
        return events; 
    }
    public ArrayList<String> getApplications() { 
        return applications; 
    }
    public ArrayList<String> getSemesters() { 
        return semesters; 
    }
}
