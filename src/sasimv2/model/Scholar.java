package sasimv2.model;

import java.time.LocalDate;

public class Scholar {
    private Student student;
    private LocalDate awardedOn;
    private ScholarStatus status = ScholarStatus.AWAITING_PLACEMENT;
    private Office office;
    private boolean worksSaturday = false;
    private LocalDate referredOn;
    private LocalDate placedOn;
    private double hoursThisSemester = 0;
    private int semestersCompleted = 0;
    private int placementAttempts = 0;

    public Scholar(Student student, LocalDate awardedOn) {
        this.student = student;
        this.awardedOn = awardedOn; 
    }

    public void refer(LocalDate date) {
        this.referredOn = date;
    }

    public void place(Office office, boolean worksSaturday, LocalDate date) {
        this.office = office;
        this.worksSaturday = worksSaturday;
        this.placedOn = date;
        this.status = ScholarStatus.ACTIVE;
        office.takeSlot();
    }

    public void countAttempt() {
        placementAttempts++;
    }

    public void addHours(double hours) {
        if (status == ScholarStatus.ACTIVE) {
            hoursThisSemester += hours;
        }
    }

    public void renew() {
        semestersCompleted++;
        hoursThisSemester = 0;
    }

    public void terminate() {
        if(office != null) {
            office.releaseSlot();
        }
        office = null;
        status = ScholarStatus.TERMINATED;
    }

    public boolean isActive() {
        return status == ScholarStatus.ACTIVE;
    }
    public Student getStudent() {
        return student;
    }
    public LocalDate getAwardedOn() {
        return awardedOn;
    }
    public ScholarStatus getStatus() {
        return status;
    }
    public Office getOffice() {
        return office;
    }
    public boolean worksSaturday() {
        return worksSaturday;
    }
    public LocalDate getReferredOn() {
        return referredOn;
    }
    public LocalDate getPlacedOn() {
        return placedOn;
    }

}
