package sasimv2.engine;

import sasimv2.model.Office;
import sasimv2.model.Scholar;

import java.util.ArrayList;

/*
pick an office with room without looking at schedule (blind matching)
*/

public class FirstAvailableMatching implements MatchingStrategy {

    @Override
    public Office choose(Scholar scholar, ArrayList<Office> officesWithRoom, SimConfig cfg) {
        if (officesWithRoom.isEmpty()) {
            return null;
        }
        return officesWithRoom.get(0); //first office with room
    }

    @Override
    public String name() {
        return "FirstAvailable";
    }
}