package sasimv2.model;

import java.time.LocalDate;

//one schoalrhsip app, abstract because eligibility will depend on applicant type, each subclass will override isEligible() (polymorphism)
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

    //each applicant has own caao eligibilty rule
    public abstract boolean isEligible(double minQpi, int minNeed);

    protected boolean passesCommonChecks(int minNeed) {
        return documentsComplete && applicant.getNeedLevel() >= minNeed;
    }
}
