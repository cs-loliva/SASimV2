package sasimv2.engine;

import sasimv2.model.Application;
import sasimv2.model.ApplicationStatus;
import sasimv2.model.Office;
import sasimv2.model.Scholar;
import sasimv2.model.ScholarStatus;
import sasimv2.model.Student;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;
import java.util.Random;

/*
start here for discrete-event sim of lifecycle of applciant
clock will move from one event to the next
*/
public class Simulation {
    private SimConfig cfg;
    private DecisionPolicy decisionPolicy;
    private MatchingStrategy matchingStrategy;
    private DataRecorder recorder;

    //event queue, return earliest first
    private PriorityQueue<Event> events = new PriorityQueue<Event>();
    private long eventCounter = 0;
    private LocalDate now;

    //one random stream per process here, all from same seed. 
    // change in strat here cannot change who applies or who is absent so differences between runs will come from strat
    private Random worldRandom;
    private Random arrivalRandom;
    private Random applicantRandom;
    private Random decisionRandom;
    private Random matchingRandom;
    private Random attendanceRandom;
    private Random gradesRandom;

    private ApplicantGenerator generator;
    private ArrayList<Office> offices = new ArrayList<Office>();
    private ArrayList<Scholar> scholars = new ArrayList<Scholar>();
    private ArrayList<Application> allApplications = new ArrayList<Application>();
    private ArrayList<Application> pendingApplications = new ArrayList<Application>();
    private ArrayList<Application> waitlist = new ArrayList<Application>(); //fifo here
    private ArrayList<Application> promoted = new ArrayList<Application>();

    public Simulation(SimConfig cfg, DecisionPolicy decisionPolicy, MatchingStrategy matchingStrategy, DataRecorder recorder) {
        this.cfg = cfg;
        this.decisionPolicy = decisionPolicy;
        this.matchingStrategy = matchingStrategy;
        this.recorder = recorder;

        long s = cfg.seed;
        worldRandom = new Random(s * 1000 + 1);
        arrivalRandom = new Random(s * 1000 + 2);
        applicantRandom = new Random(s * 1000 + 3);
        decisionRandom = new Random(s * 1000 + 4);
        matchingRandom = new Random(s * 1000 + 5);
        attendanceRandom = new Random(s * 1000 + 6);
        gradesRandom = new Random(s * 1000 + 7);

        generator = new ApplicantGenerator(applicantRandom, cfg);
    }
    
    //main loop here
    public void run() {
        buildOffices();
        scheduleCalendar();
        while (!events.isEmpty()) {
            Event e = events.poll();
            now = e.getDate();
            e.process(this);
        }
        recorder.finish(allApplications, promoted);
    }
    //add event to queue keeping same day, same priorit in insert order
    public void schedule(Event e) {
        e.setOrder(eventCounter);
        eventCounter++;
        events.add(e);
    }

    //offices will get 1 of 3 patterns of availability (this is assumed)
    private void buildOffices() {
        for (int i = 0; i < cfg.officeCount; i++) {
            double r = worldRandom.nextDouble();
            int open;
            int close;
            if (r < 0.45) { //0700-1900
                open = 0;
                close = 124;
            } else if (r < 0.75) { //0800-1700
                open = 2;
                close = 20;
            } else { //1200-1900
                open = 10;
                close = 24;
            }
            offices.add(new Office("Office " + i, open, close, cfg.slotsPerOffice));
        }
    }

    //put fixed date of simulated school year on event queue here
    private void scheduleCalendar() {
        for (int y = cfg.firstSchoolYear; y < cfg.firstSchoolYear + cfg.years; y++) {
            LocalDate open = LocalDate.of(y - 1, 11, 3); 
            LocalDate deadline = LocalDate.of(y, 3, 13); 
            LocalDate committee = LocalDate.of(y, 4, 15);
            LocalDate sem1Start = LocalDate.of(y, 8, 3);
            LocalDate sem1End = LocalDate.of(y, 12, 18);
            LocalDate sem2Start = LocalDate.of(y + 1, 1, 4);
            LocalDate sem2End = LocalDate.of(y + 1, 5, 21);
            LocalDate results = sem1Start.minusWeeks(3);

            //applicants per day = applicants per cycle / days in app window
            long windowDays = daysBetween(open, deadline);
            double rate = cfg.applicantsPerCycle / (double) windowDays;
            schedule(new ApplicationEvent(open, 0.0, deadline, rate));
            schedule(new CommitteeSessionEvent(committee));
            schedule(new ResultReleaseEvent(results));

            //1 weekevent every modnay, start from monday of results week
            LocalDate monday = results;
            while (monday.getDayOfWeek() != DayOfWeek.MONDAY) {
                monday = monday.minusDays(1);
            }
            while (!monday.isAfter(sem1End)) {
                schedule(new WeekEvent(monday, sem1Start, sem1End));

                monday = monday.plusWeeks(1);
            }
            while (!monday.isAfter(sem2End)) {
                schedule(new WeekEvent(monday, sem2Start, sem2End));
                
                monday = monday.plusWeeks(1);
            }

            schedule(new SemesterEndEvent(sem1End, "AY" + y + "-1"));
            schedule(new SemesterEndEvent(sem2End, "AY" + y + "-2"));
        }
    }

    //num of days from one date to another
    public static long daysBetween(LocalDate from, LocalDate to) {
        return to.toEpochDay() - from.toEpochDay();
    }

    //ACTIONS USED BY EVENTS HERE
    public void addApplication(Application a) {
        allApplications.add(a);
        pendingApplications.add(a);
    }

    //gives committee every application received since lst session
    public ArrayList<Application> takePendingApplications() {
        ArrayList<Application> batch = new ArrayList<Application>(pendingApplications);
        pendingApplications.clear();
        return batch;
    }

    public void addScholar(Scholar s) {
        scholars.add(s);
    }
    public void addToWaitlist(Application a) {
        waitlist.add(a);
    }
    public void clearWaitlist() {
        waitlist.clear();
    }

    //here be slots not taken by a current scholar
    public int openSlots() {
        int taken = 0;
        for (Scholar s : scholars) {
            if (s.getStatus() == ScholarStatus.TERMINATED) {
                taken++;
            }
        }
        int open = cfg.scholarSlots - taken;
        if (open < 0) {
            open = 0;
        }
        return open;
    }

    //fill open slots from front of waitlist
    public int promoteFromWaitlist(LocalDate date) {
        int count = 0;
        while (openSlots() > 0 && !waitlist.isEmpty()) {
            Application a = waitlist.remove(0);

            a.setStatus(ApplicationStatus.APPROVED);
            promoted.add(a);

            Scholar s = new Scholar(a.getApplicant(), date);
            s.refer(date);
            scholars.add(s);

            recorder.event(date, "PROMOTED", a.getApplicant().getId(), a.type());
        
            count++;
        }
        return count;
    }

    //every sholar referred with no office will try once: strat will pick an office
    //office head checks schedule, returns how many were placed
    public int tryPlacements(LocalDate date) {
        int placed = 0;
        for (Scholar s : scholars) {
            boolean waiting  = s.getStatus() == ScholarStatus.AWAITING_PLACEMENT && s.getReferredOn() != null;
            if(!waiting) {
                continue;
            }
            s.countAttempt();

            //offices with free slot, random
            ArrayList<Office> withRoom = new ArrayList<Office>();
            for (Office o : offices) {
                if (o.hasRoom()) {
                    withRoom.add(o);
                }
            }
            Collections.shuffle(withRoom, matchingRandom);

            Office office = matchingStrategy.choose(s, withRoom, cfg);
            if (office == null) {
                recorder.noOffice();
                
                continue;
            }

            //office head check here
            //check if free 3hr block on weekday
            if (!office.fitsWeekdays(s.getStudent().getTimetable(), cfg.dutyCells())) {
                recorder.mismatch();
                recorder.event(date, "SCHEDULE_MISMATCH", s.getStudent().getId(), office.getName());
                
                continue;
            }

            boolean saturday = false;
            if (cfg.saturdayDuty) {
                saturday = office.fitsSaturday(s.getStudent().getTimetable(), cfg.dutyCells());
            }

            s.place(office, saturday, date);
            recorder.placed(daysBetween(s.getReferredOn(), date));
            recorder.event(date, "PLACED", s.getStudent().getId(), office.getName());

            placed++;
        }
        return placed;
    }
    //hours renderd in one duty day
    public double attendanceHours() {
        double r = attendanceRandom.nextDouble();
        if (r < cfg.pAbsent) {
            return 0;
        }
        if (r < cfg.pAbsent + cfg.pLate) {
            return SimConfig.DUTY_HOURS_PER_DAY - 0.5;
        }
        return SimConfig.DUTY_HOURS_PER_DAY;
    }

    //new semester grades here, small random change from current qpi
    public void simulateGrades(Student st) {
        double q = st.getQpi() + cfg.gradeDrift * gradesRandom.nextGaussian();
        if (q < 1.0) {
            q = 1.0;
        }
        if (q > 4.0 ) {
            q = 4.0;
        }
        q = Math.round(q * 100) / 100.0;
        boolean failingMark = gradesRandom.nextDouble() < cfg.pFailingMark;

        st.updateGrades(q, failingMark);
    }

    //narration
    public void say(String line) {
        if (cfg.verbose) {
            System.out.println(line);
        }
    }

    //getters here
    public SimConfig getConfig() {
        return cfg;
    }
    public DecisionPolicy getDecisionPolicy() {
        return decisionPolicy;
    }
    public MatchingStrategy getMatchingStrategy() {
        return matchingStrategy;
    }
    public DataRecorder getRecorder() {
        return recorder;
    }
    public ApplicantGenerator getGenerator() {
        return generator;
    }
    public Random getArrivalRandom() {
        return arrivalRandom;
    }
    public Random getDecisionRandom() {
        return decisionRandom;
    }
    public ArrayList<Scholar> getScholars() {
        return scholars;
    }
    public ArrayList<Office> getOffices() {
        return offices;
    }
    public LocalDate getNow() {
        return now;
    }
 } 
