package sasimv2;

import sasimv2.engine.DataRecorder;
import sasimv2.engine.DecisionPolicy;
import sasimv2.engine.Experiment;
import sasimv2.engine.FirstAvailableMatching;
import sasimv2.engine.LotteryPolicy;
import sasimv2.engine.MatchingStrategy;
import sasimv2.engine.NeedFirstPolicy;
import sasimv2.engine.ScheduleFitMatching;
import sasimv2.engine.SimConfig;
import sasimv2.engine.Simulation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Map;

public class Main {
    
    public static void main(String[] args) throws IOException {
        SimConfig cfg = new SimConfig();
        boolean experiment = false;
        int seeds = 30;
        String policy = "need";
        String matching = "fit";
        String out = "output";

        // read the command-line options one by one
        int i = 0;
        while (i < args.length) {
            String option = args[i];
            if (option.equals("--experiment")) {
                experiment = true;
            } else if (option.equals("--seed")) {
                i++;
                cfg.seed = Long.parseLong(args[i]);
            } else if (option.equals("--seeds")) {
                i++;
                seeds = Integer.parseInt(args[i]);
            } else if (option.equals("--years")) {
                i++;
                cfg.years = Integer.parseInt(args[i]);
            } else if (option.equals("--policy")) {
                i++;
                policy = args[i];
            } else if (option.equals("--matching")) {
                i++;
                matching = args[i];
            } else if (option.equals("--weekdays-only")) {
                cfg.saturdayDuty = false;
            } else if (option.equals("--out")) {
                i++;
                out = args[i];
            } else {
                System.out.println("Unknown option: " + option);
                return;
            }
            i++;
        }

        if (experiment) {
            System.out.println("SASimV2 experiment: 5 scenarios x " + seeds + " seeds");
            Experiment exp = new Experiment(cfg, seeds, new File(out, "experiment"));
            exp.run(Experiment.defaultScenarios());

            return;
        }

        //demo
        DecisionPolicy dp;
        if (policy.equals("lottery")) {
            dp = new LotteryPolicy();
        } else {
            dp = new NeedFirstPolicy();
        }

        MatchingStrategy ms;
        if (matching.equals("first")) {
            ms = new FirstAvailableMatching();
        } else {
            ms = new ScheduleFitMatching();
        }

        cfg.verbose = true;

        String scenario = dp.name() + "+" + ms.name();
        if (!cfg.saturdayDuty) {
            scenario = scenario + "+WeekdaysOnly";
        }
        System.out.println("SASim demo | seed " + cfg.seed + " | " + scenario + " | " + cfg.years + " school years\n");

        DataRecorder rec = new DataRecorder(cfg.seed, scenario, true);
        Simulation sim = new Simulation(cfg, dp, ms, rec);
        sim.run();

        System.out.println("\nSummary of this run:");
        Map<String, Double> summary = rec.summary();
        for (String metric : summary.keySet()) {
            System.out.printf("  %-28s %10.2f%n", metric, summary.get(metric));
        }

        File dir = new File(out, "demo");
        dir.mkdirs();
        writeCsv(new File(dir, "bronze_events.csv"), DataRecorder.EVENTS_HEADER, rec.getEvents());
        writeCsv(new File(dir, "silver_applications.csv"), DataRecorder.APPLICATIONS_HEADER, rec.getApplications());
        writeCsv(new File(dir, "silver_scholar_semesters.csv"), DataRecorder.SEMESTERS_HEADER, rec.getSemesters());
        System.out.println("\nCSV files written to " + dir.getAbsolutePath());
    }

    //Writes header line + every row to a CSV file
    private static void writeCsv(File file, String header, ArrayList<String> rows) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter(file));
        writer.println(header);
        for (String row : rows) {
            writer.println(row);
        }
        writer.close();
    }
}
