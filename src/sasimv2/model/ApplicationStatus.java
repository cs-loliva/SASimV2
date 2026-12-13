package sasimv2.model;

public enum ApplicationStatus {
    SUBMITTED, 
    NOT_QUALIFIED, //failed an eligibility rule
    APPROVED, 
    WAITLISTED,
    NOT_A_PRIORITY
}