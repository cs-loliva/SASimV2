package sasimv2.model;

import java.util.LocalDate;

public abstract class Application {
    private Student applicant;
    private LocalDate submittedOn;
    private boolean documentsComplete;
    private double qpiAtSubmission; //snapshot of qpi
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;
    
    protected Application(Student applicant, LocalDate submittedOn, boolean documentsComplete) {
        this.applicant = applicant;
        this.submittedOn = submittedOn;
        this.documentsComplete = documentsComplete;
        this.qpiAtSubmission = applicant.getQpi();
    }

    public abstract boolean isEligible(double minQpi, int minNeed);

    protected boolean passesCommonChecks(int minNeed) {
        return documentsComplete && applicant.getNeedLevel() >= minNeed;
    }
}
