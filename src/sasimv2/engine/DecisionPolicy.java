package sasimv2.engine;

import sasimv2.model.Application;

import java.util.ArrayList;
import java.util.Random;

//how the committee orders applicants (criteria was not disclosed)
public interface DecisionPolicy { //returns eligible applications in order of awarding by comm
    ArrayList<Application> rank(ArrayList<Application> eligible, Random random);

    String name();
}
