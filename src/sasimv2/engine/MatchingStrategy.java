package sasimv2.engine;

import sasimv2.model.Office;
import sasimv2.model.Scholar;

import java.util.ArrayList;

/*
how a student with a referral will end up in an office
office head checks schedule, if mismatch try again next week
*/
public interface MatchingStrategy {
    Office choose(Scholar scholar, ArrayList<Office> officesWithRoom, SimConfig cfg);
    
    String name();
}