package sasimv2.engine;

import sasimv2.model.Scholar;
import sasimv2.model.ScholarStatus;

import java.time.LocalDate;

//results are out 3 weeks before class starts
public class ResultReleaseEvent extends Event {

    public ResultReleaseEvent(LocalDate date) {
        super(date, 3);
    }

    @Override
    public void process(Simulation sim) {
        int referred = 0;

        for (Scholar s : sim.getScholars()) {
            if (s.getStatus() == ScholarStatus.AWAITING_PLACEMENT && s.getReferredOn() == null) {
                s.refer(getDate());
                sim.getRecorder().event(getDate(), "REFERRED", s.getStudent().getId(), "");
                
                referred++;
            }
        }
        sim.say(String.format("%s  Results released: %d referral letters issued", getDate(), referred));
    }
}