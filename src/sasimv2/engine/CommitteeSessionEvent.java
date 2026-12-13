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
        sim.clearWaitlist(); //last cycle's waitlist expires

        //1. screening: remove those who fail an eligibility check, and keep the rest for ranking
        ArrayList<Application> eligible = new ArrayList<Application>();
        for (Application a : sim.takePendingApplications()) {
            if (a.isEligible(SimConfig.MIN_QPI, sim.getCfg().minNeedLevel)) {
                eligible.add(a);
            } else {
                decide(sim, a, ApplicationStatus.NOT_QUALIFIED);
            }
        }

        //2. ranking: the order depends on the policy in use
        ArrayList<Application> ranked = sim.getDecisionPolicy().rank(eligible, sim.getDecisionRandom());

        //3. fill open slots first, then the waitlist, the rest are not a priority
        for (Application a : ranked) {
            if (sim.openSlots() > 0) {
                decide(sim, a, ApplicationStatus.APPROVED);
                sim.addScholar(new Scholar(a.getApplicant(), getDate()));
            } else if (sim.getWaitlist().size() < sim.getCfg().waitlistSize) {
                decide(sim, a, ApplicationStatus.WAITLISTED);
                sim.addToWaitlist(a);
            } else {
                decide(sim, a, ApplicationStatus.NOT_A_PRIORITY);
            }
        }
        sim.say("committee: " + eligible.size() + " eligible, waitlist " + sim.getWaitlist().size());
    }

    //sets the status and logs it
    private void decide(Simulation sim, Application a, ApplicationStatus status) {
        a.setStatus(status);
        sim.getRecorder().event(getDate(), status.name(), a.getApplicant().getId(), a.type());
    }
}