package sasimv2.engine;

import sasimv2.model.Scholar;
import sasimv2.model.ScholarStatus;
import sasimv2.model.Student;

import java.time.LocalDate;

//end of semester: new grades, then renewal or termination
public class SemesterEndEvent extends Event {
    private String label; //ex. SY2026-1

    public SemesterEndEvent(LocalDate date, String label) {
        super(date, 5); //priority 5, after the last week's duty
        this.label = label;
    }

    @Override
    public void process(Simulation sim) {
        SimConfig cfg = sim.getConfig();
        int renewed = 0, lowHours = 0, lowGrades = 0, neverPlaced = 0;

        for (Scholar s : sim.getScholars()) {
            //only referred scholars who are still in the program
            if (s.getStatus() == ScholarStatus.TERMINATED) {
                continue;
            }
            if (s.getReferredOn() == null) { //awarded but not yet referred (next AY)
                continue;
            }

            Student st = s.getStudent();
            sim.simulateGrades(st);

            String outcome;
            if (s.getStatus() == ScholarStatus.AWAITING_PLACEMENT) {
                outcome = "NEVER_PLACED";
                neverPlaced++;
            } else if (s.getHoursThisSemester() < SimConfig.REQUIRED_HOURS) {
                outcome = "LOW_HOURS";
                lowHours++;
            } else if (!st.meetsAcademicStanding(SimConfig.MIN_QPI)) {
                outcome = "LOW_GRADES";
                lowGrades++;
            } else {
                outcome = "RENEWED";
                renewed++;
            }
            //record first, renew() and terminate() reset the hours and office
            sim.getRecorder().scholarSemester(label, s, outcome);
            sim.getRecorder().event(getDate(), outcome, st.getId(), String.format("%.1f h", s.getHoursThisSemester()));

            if (outcome.equals("RENEWED")) {
                s.renew();
            } else {
                s.terminate(); //frees the office slot
            }
        }
        //freed scholarship slots go to the waitlist (if enabled)
        int promoted = 0;
        if (cfg.promoteFromWaitlist) {
            promoted = sim.promoteFromWaitlist(getDate());  
        }

        sim.say(String.format("%s End of %s: %d renewed, %d short of %d h, %d low grades, %d never placed; %d promoted from waitlist", getDate(), label, renewed, lowHours, SimConfig.REQUIRED_HOURS, lowGrades, neverPlaced, promoted));

    }
}
