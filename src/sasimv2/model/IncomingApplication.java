package sasimv2.model;

import java.time.LocalDate;
/*
app of incoming freshman rules: 
- pas ito scholarship exam
- docs complete
*/
public class IncomingApplication extends Application{
    public boolean passedExam;

    public IncomingApplication(Student applicant, LocalDate submittedOn, boolean documentsComplete, boolean passedExam) {
        super(applicant, submittedOn, documentsComplete);
        this.passedExam = passedExam;
    }

    @Override
    public boolean isEligible(double minQpi, int minNeed) {
        return passesCommonChecks(minNeed) && passedExam;
    }

    @Override
    public String type() {
        return "INCOMING";
    }
    private boolean hasPassedExam() {
        return passedExam;
    }
}
