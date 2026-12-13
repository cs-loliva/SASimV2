package sasimv2.engine;

import sasimv2.model.Office;
import sasimv2.model.Scholar;
import sasimv2.model.Timetable;

import java.util.ArrayList;

//assumption here is that student and office coordinate on schedule before placing
public class ScheduleFitMatching implements MatchingStrategy {
    @Override
    public Office choose(Scholar scholar, ArrayList<Office> officesWithRoom, SimConfig cfg) {
        Timetable timetable = scholar.getStudent().getTimetable();

        //list is already shuffled by the caller, so taking the first fit
        //does not always favor the same office
        for (Office office : officesWithRoom) {
            //fits only if EVERY weekday (mon-fri) has a free duty block within office hours
            //the block may start at a different time on each day
            //saturday is not checked here
            if (office.fitsWeekdays(timetable, cfg.dutyCells())) {
                return office;
            }
        }
        return null; //no office fits the class schedule, try again next week
    }

    @Override
    public String name() {
        return "ScheduleFit";
    }
}