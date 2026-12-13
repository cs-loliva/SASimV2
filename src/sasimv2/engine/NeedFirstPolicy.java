package sasimv2.engine;

import sasimv2.model.Application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

//assumption here is that highest financial need first, if tied break by QPI
//class will implement 2 interfaces: DecicionPolicy(what comm does) and Comparator (how apps are compared when sorting)
public class NeedFirstPolicy implements DecisionPolicy, Comparator<Application> {
    @Override
    public ArrayList<Application> rank(ArrayList<Application> eligible, Random random) {
        ArrayList<Application> sorted = new ArrayList<Application>(eligible);
        Collections.sort(sorted, this); //to use compare() below
        return sorted;
    }

    // if a comes first then neg(-), else pos(+) if b comes first, 0 if tied
    @Override
    public int compare(Application a, Application b) {
        int needA = a.getApplicant().getNeedLevel();
        int needB = b.getApplicant().getNeedLevel();
        if (needA != needB) {
            return Integer.compare(needB, needA); //higher need first
        }
        double qpiA = a.getApplicant().getQPI();
        double qpiB = b.getApplicant().getQPI();
        return Double.compare(qpiB, qpiA); //higher QPI first
    }

    @Override
    public String name() {
        return "NeedFirst";
    }
    
}
