package sasimv2.model;

public class ContinuingApplication extends Application {
    public ContinuingApplication(Student applicant, LocalDate submittedOn, boolean documentsComplete) {
        super(applicant, submittedOn, documentsComplete);
    }

    @Override
    public boolean isEligible(double minQpi, int minNeed) {
        return passesCommonChecks(minNeed) && getApplicant().meetsAcademicStanding(minQPi);
    }

    @Override
    public String type() {
        return "CONTINUING";
    }
}
