package sasimv2.model;
import java.time.LocalDate;


import java.time.LocalDate;
/*app of a continuing student. rule is:
- Documents must be complete
-  must have a minimum QPI of 2.5
-  no failing grades (F/AF/INC)
*/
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
