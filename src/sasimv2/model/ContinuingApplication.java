package sasimv2.model;
import java.time.LocalDate;


public class ContinuingApplication extends Application {
    public ContinuingApplication(Student applicant, LocalDate submittedOn, boolean documentsComplete) {
        super(applicant, submittedOn, documentsComplete);
    }

    @Override
    public boolean isEligible(double minQpi, int minNeed) {
        return passesCommonChecks(minNeed) && getApplicant().meetsAcademicStanding(minQpi);
    }

    @Override
    public String type() {
        return "CONTINUING";
    }
}
