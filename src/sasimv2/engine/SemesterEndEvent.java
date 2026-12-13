package sasimv2.engine;

import sasimv2.model.Scholar;
import sasimv2.model.ScholarStatus;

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
        for (Scholar s : sim.getScholars()) {
            //only referred scholars who are still in the program
            if (s.getStatus() == ScholarStatus.TERMINATED || s.getReferredOn() == null) {
                continue;
            }
            sim.simulateGrades(s.getStudent());
            String outcome = outcomeOf(s);

            //record first, renew() and terminate() reset the hours and office
            sim.getRecorder().scholarSemester(label, s, outcome);
            sim.getRecorder().event(getDate(), outcome, s.getStudent().getId(), label);

            if (outcome.equals("RENEWED")) {
                s.renew();
            } else {
                s.terminate(); //frees the office slot
            }
        }
        //freed scholarship slots go to the waitlist (if enabled)
        int count = sim.promoteFromWaitlist(getDate());
        sim.say(label + " ended, promoted " + count);
    }

    //checked in this order, report the first problem found
    private String outcomeOf(Scholar s) {
        if (s.getPlacedOn() == null) {
            return "NEVER_PLACED";
        }
        if (s.getHoursThisSemester() < SimConfig.REQUIRED_HOURS) {
            return "LOW_HOURS";
        }
        if (!s.getStudent().meetsAcademicStanding(SimConfig.MIN_QPI)) {
            return "LOW_GRADES";
        }
        return "RENEWED";
    }
}