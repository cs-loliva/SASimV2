package sasimv2.engine;

import sasimv2.model.Application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

//assumption here is that every applicant has the same chance (baseline here ignores need)
public class LotteryPolicy implements DecisionPolicy {
    @Override
    public ArrayList<Application> rank(ArrayList<Application> eligible, Random ranom) {
        ArrayList<Application> shuffled = new ArrayList<Application>(eligible);
        Collections.shuffle(shuffled, ranom);
        return shuffled;
    }

    @Override
    public String name() {
        return "Lottery";
    }
}
