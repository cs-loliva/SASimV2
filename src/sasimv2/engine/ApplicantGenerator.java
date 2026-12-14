package sasimv2.engine;

import sasimv2.model.Application;
import sasimv2.model.ContinuingApplication;
import sasimv2.model.IncomingApplication;
import sasimv2.model.Student;
import sasimv2.model.Timetable;

import java.time.LocalDate;
import java.util.Random;

//synthetic applicant generator
public class ApplicantGenerator {
    private Random random;
    private SimConfig cfg;
    private int count = 0;

    //standard class time with timetable cells
    private static final int[] MWF_STARTS = {1, 3, 5, 7, 9, 13, 15, 17, 19, 21}; //one hour classes from 0730

    private static final int[] TTH_STARTS = {1, 4, 7, 12, 15, 18, 21}; //1.5h classes from 0730

    private static final int[] MWF_DAYS = {0, 2, 4}; //MWF

    private static final int[] TTH_DAYS = {1, 3};
    //TTh

    public ApplicantGenerator(Random random, SimConfig cfg) {
        this.random = random;
        this.cfg = cfg;
    }

    //applicant + application 
    public Application newApplication(LocalDate date) {
        count++;

        boolean incoming = random.nextDouble() < cfg.incomingShare;

        double qpi;
        if (incoming) {
            qpi = 2.95 + 0.40 * random.nextGaussian();
        } else {
            qpi = 2.85 + 0.50 * random.nextGaussian();
        }
        qpi = clamp(qpi);

        //only continuing students can have failing marks
        boolean failing = false;
        if (!incoming) {
            failing = random.nextDouble() < cfg.pFailingMark;
        }

        String id = String.format("S%05d", count);
        int need = needLevel();
        Timetable timetable = makeTimetable();
        Student s = new Student(id, incoming, need, timetable, qpi, failing);

        boolean docs = random.nextDouble() >= cfg.pDocumentsMissing; 
        if (incoming) {
            boolean passedExam = random.nextDouble() < cfg.pExamPass;
            return new IncomingApplication(s, date, docs, passedExam);
        }
        return new ContinuingApplication(s, date, docs);
    }

    //need level here 1-5, analoging a skew to the higher end to simulate applicant self-selection
    private int needLevel() {
        double r = random.nextDouble();

        if (r < 0.10) {
            return 1;
        } else if (r < 0.25) {
            return 2;
        } else if (r < 0.50) {
            return 3;
        } else if (r < 0.80) {
            return 4;
        } else {
            return 5;
        }
    }

    private Timetable makeTimetable() {
        Timetable t = new Timetable();
        int courses = 5 + random.nextInt(3);
        for (int i = 0; i < courses; i++) {
            //try up to 20 random slots
            for (int tries = 0; tries < 20; tries++) {
                boolean mwf = random.nextBoolean();
                int length; 
                int start;
                int[] days;
                if (mwf) {
                    length = 2; //2cells = 1h
                    start = MWF_STARTS[random.nextInt(MWF_STARTS.length)];
                    days = MWF_DAYS; 
                } else {
                    length = 3; //1.5h
                    start = TTH_STARTS[random.nextInt(TTH_STARTS.length)];
                    days = TTH_DAYS;
                }

                if (fitsAll(t, days, start, length)) {
                    for (int d : days) {
                        t.addClass(d, start, length);
                    }
                    break;
                }
            }
        }

        if (random.nextDouble() < 0.30) {
            int saturdayStart = 2 + 6 * random.nextInt(3);

            t.addClass(5, saturdayStart, 6);
        }
        return t;
    }
    //true if class block fits on all given days
    private boolean fitsAll(Timetable t, int[] days, int start, int length) {
        for (int d : days) {
            if (!t.isFree(d, start, length)) {
                return false;
            }
        }
        return true;
    }

    //keep qpi in range and rounds to 2 decimal places
    private static double clamp(double q) {
        if (q < 1.0) {
            q = 1.0;
        }
        if (q > 4.0) {
            q = 4.0;
        }
        return Math.round(q * 100) / 100.0;
    }
}
