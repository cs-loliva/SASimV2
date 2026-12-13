package sasimv2.engine;

import sasimv2.model.Office;
import sasimv2.model.Scholar;

import java.util.ArrayList;

//assumption here is that student and office coordinate on schedule before placing
public class ScheduleFitMatching implements MatchingStrategy {

    @Override
    public Office choose(Scholar scholar, ArrayList<Office> officesWithRoom, SimConfig cfg) {
        //list is already shuffled by the caller, so taking the first fit
        //does not always favor the same office
        for (Office o : officesWithRoom) {
            //fits only if EVERY weekday (mon-fri) has a free duty block within office hours
            //the block may start at a different time on each day
            //saturday is not checked here
            if (o.fitsWeekdays(scholar.getStudent().getTimetable(), cfg.dutyCells())) {
                return o;
            }
        }
        return null; //no office fits the class schedule, try again next week
    }

    @Override
    public String name() {
        return "ScheduleFit";
    }
}