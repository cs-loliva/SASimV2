package sasimv2.engine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;

//
public class Experiment {
    public static class Scenario {
        private String name;
        private DecisionPolicy policy;
        private MatchingStrategy matching;
        private boolean saturdayDuty;

        public Scenario(String name, DecisionPolicy policy, MatchingStrategy matching, boolean saturdayDuty) {
            this.name = name;
            this.policy = policy;
            this.matching = matching;
            this.saturdayDuty = saturdayDuty;
        }

        //getters here
        public String getName() {
            return name;
        }
        public DecisionPolicy getPolicy() {
            return policy;
        }
        public MatchingStrategy getMatching() {
            return matching;
        }
        public boolean isSaturdayDuty() {
            return saturdayDuty;
        }
    }
    private SimConfig base;
    private int seeds;
    private File outDir;

    //results.get(scene name).get(metric) = val of metric for every seed
    private LinkedHashMap<String, LinkedHashMap<String, ArrayList<Double>>> results =
            new LinkedHashMap<String, LinkedHashMap<String, ArrayList<Double>>>();
    
    public Experiment(SimConfig base, int seeds, File outDir) {
        this.base = base;
        this.seeds = seeds;
        this.outDir = outDir;
    }

    //5 scenes in paper
    public static ArrayList<Scenario> defaultScenarios() {
        ArrayList<Scenario> list = new ArrayList<Scenario>();
        list.add(new Scenario("NeedFirst+ScheduleFit", new NeedFirstPolicy(), new ScheduleFitMatching(), true));
        list.add(new Scenario("NeedFirst+FirstAvailable", new NeedFirstPolicy(), new FirstAvailableMatching(), true));
        list.add(new Scenario("Lottery+ScheduleFit", new LotteryPolicy(), new ScheduleFitMatching(), true));
        list.add(new Scenario("Lottery+FirstAvailable", new LotteryPolicy(), new FirstAvailableMatching(), true));
        list.add(new Scenario("NeedFirst+ScheduleFit+WeekdaysOnly", new NeedFirstPolicy(), new ScheduleFitMatching(), false));
        return list;
    }

    public void run(ArrayList<Scenario> scenarios) throws IOException {
        outDir.mkdirs();
        PrintWriter bronze = openCsv("bronze_events.csv", DataRecorder.EVENTS_HEADER);
        PrintWriter silverApps = openCsv("silver_applications.csv", DataRecorder.APPLICATIONS_HEADER);
        PrintWriter silverSems = openCsv("silver_scholar_semesters.csv", DataRecorder.SEMESTERS_HEADER);

        for (Scenario sc : scenarios) {
            LinkedHashMap<String, ArrayList<Double>> perMetric = new LinkedHashMap<String, ArrayList<Double>>();

            for (int i = 0; i < seeds; i++) {
                SimConfig cfg = base.copy();
                cfg.seed = base.seed + i;
                cfg.saturdayDuty = sc.isSaturdayDuty();
                cfg.verbose = false;

                // raw is kept for first seed only
                boolean keepEvents = (i == 0);
                DataRecorder rec = new DataRecorder(cfg.seed, sc.getName(), keepEvents);
                Simulation sim = new Simulation(cfg, sc.getPolicy(), sc.getMatching(), rec);
                sim.run();

                // write the raw data for the first seed only
                writeRows(bronze, rec.getEvents());
                writeRows(silverApps, rec.getApplications());
                writeRows(silverSems, rec.getSemesters());

                // add this* seed's value of every metric to list
                LinkedHashMap<String, Double> summary = rec.summary();
                for (String metric : summary.keySet()) {
                    if (!perMetric.containsKey(metric)) {
                        perMetric.put(metric, new ArrayList<Double>());
                    }
                    perMetric.get(metric).add(summary.get(metric));
                }
            }
            results.put(sc.getName(), perMetric);
            System.out.println("  done: " + sc.getName() + " (" + seeds + " seeds)");
        }

        bronze.close();
        silverApps.close();
        silverSems.close();

        writeGold();
        printTable();
    }

    //GOLD LAYER here
    private void writeGold() throws IOException {
        PrintWriter gold = openCsv("gold_summary.csv", "scenario,metric,n,mean,sd,ci95_low,ci95_high");
        for (String scenario : results.keySet()) {
            LinkedHashMap<String, ArrayList<Double>> perMetric = results.get(scenario);
            for (String metric : perMetric.keySet()) {
                ArrayList<Double> values = perMetric.get(metric);
                double[] s = stats(values);
                gold.printf("%s,%s,%d,%.3f,%.3f,%.3f,%.3f%n", scenario, metric, values.size(), s[0], s[1], s[2], s[3]);
            }
        }
        gold.close();
    }

    //statistics: mean, sd, 95% confidence interval
    static double[] stats(ArrayList<Double> values) {
        int n = values.size();

        double sum = 0;
        for (double x : values) {
            sum += x;
        }
        double mean = sum / n;

        double squares = 0;
        for (double x : values) {
            squares += (x - mean) * (x - mean);
        }

        double sd = 0;
        double t = 0;
        if (n > 1) {
            sd = Math.sqrt(squares / (n - 1));
            t = 1.96 + 2.4 / (n - 1); // close to the t critical value for small n
        }
        double half = t * sd / Math.sqrt(n);

        double[] result = new double[4];
        result[0] = mean;
        result[1] = sd;
        result[2] = mean - half;
        result[3] = mean + half;
        return result;
    }

    //print mean of all metric
    private void printTable() {
        ArrayList<String> names = new ArrayList<String>(results.keySet());
        System.out.println();
        System.out.printf("%-28s", "metric (mean of " + seeds + " seeds)");
        for (int i = 0; i < names.size(); i++) {
            System.out.printf("%14s", "S" + (i + 1));
        }
        System.out.println();

        LinkedHashMap<String, ArrayList<Double>> first = results.get(names.get(0));
        for (String metric : first.keySet()) {
            System.out.printf("%-28s", metric);
            for (String name : names) {
                double mean = stats(results.get(name).get(metric))[0];
                System.out.printf("%14.2f", mean);
            }
            System.out.println();
        }

        System.out.println();
        for (int i = 0; i < names.size(); i++) {
            System.out.println("  S" + (i + 1) + " = " + names.get(i));
        }
        System.out.println("\nCSV files written to " + outDir.getAbsolutePath());
    }

    private PrintWriter openCsv(String fileName, String header) throws IOException {
        PrintWriter w = new PrintWriter(new FileWriter(new File(outDir, fileName)));
        w.println(header);
        return w;
    }

    private void writeRows(PrintWriter w, ArrayList<String> rows) {
        for (String row : rows) {
            w.println(row);
        }
    }
}
