package sasimv2.engine;

import sasimv2.model.Application;
import sasimv2.model.ApplicationStatus;
import sasimv2.model.Scholar;

import java.time.LocalDate;
import java.util.ArrayList;

//the collegiate committee on scholarships decides on all waiting applications
public class CommitteeSessionEvent extends Event {
    public CommitteeSessionEvent(LocalDate date) {
        super(date, 2); //priority 2
    }

    @Override
    public void process(Simulation sim) {
        SimConfig cfg = sim.getConfig();
        sim.clearWaitlist(); //last cycle's waitlist expires

        //1. screening: remove those who fail an eligibility check, and keep the rest for ranking
        ArrayList<Application> eligible = new ArrayList<Application>();
        for (Application a : sim.takePendingApplications()) {
            if (a.isEligible(SimConfig.MIN_QPI, cfg.minNeedLevel)) {
                eligible.add(a);
            } else {
                a.setStatus(ApplicationStatus.NOT_QUALIFIED);
            }
        }

        //2. ranking: the order depends on the policy in use
        ArrayList<Application> ranked = sim.getDecisionPolicy().rank(eligible, sim.getDecisionRandom());
        int open = sim.openSlots();
        int approved = 0, waitlisted = 0, notPriority = 0;

        //3. fill open slots first, then the waitlist, the rest are not a priority
        for (Application a : ranked) {
            if (approved < open) {
                a.setStatus(ApplicationStatus.APPROVED);
                sim.addScholar(new Scholar(a.getApplicant(), getDate()));

                approved++;
            } else if (waitlisted < cfg.waitlistSize) {
                a.setStatus(ApplicationStatus.WAITLISTED);
                sim.addToWaitlist(a);

                waitlisted++;
            } else {
                a.setStatus(ApplicationStatus.NOT_A_PRIORITY);

                notPriority++;
            }

            sim.getRecorder().event(getDate(), a.getStatus().name(), a.getApplicant().getId(), a.type());
        }
        sim.say(String.format("%s Committee session: %d eligible, %d open slots -> %d approved, %d waitlisted, %d not a priority", getDate(), eligible.size(), open, approved, waitlisted, notPriority));
    }
}
