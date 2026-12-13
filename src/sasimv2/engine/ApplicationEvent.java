package sasimv2.engine;

import sasimv2.model.Application;

import java.time.LocalDate;

/*
 One applicant submits -> next arrival is scheduled after an exponential gap,
 arrivals a Poisson process over the application window
 */
public class ApplicationEvent extends Event {
    private LocalDate windowOpen;
    private LocalDate deadline;
    private double dayOffset;
    private double ratePerDay;

    public ApplicationEvent(LocalDate windowOpen, double dayOffset, LocalDate deadline, double ratePerDay) {
        super(windowOpen.plusDays((long) dayOffset), 1);
        this.windowOpen = windowOpen;
        this.dayOffset = dayOffset;
        this.deadline = deadline;
        this.ratePerDay = ratePerDay;
    }


    @Override
    public void process(Simulation sim) {
        Application a = sim.getGenerator().newApplication(getDate());
        sim.addApplication(a);
        sim.getRecorder().event(getDate(), "APPLIED", a.getApplicant().getId(), a.type());

        double next = dayOffset + exponentialGap(sim);
        if (!windowOpen.plusDays((long) next).isAfter(deadline)) {
            sim.schedule(new ApplicationEvent(windowOpen, next, deadline, ratePerDay));
        }
    }

    // rate gives an exponential waiting time in days 
    private double exponentialGap(Simulation sim) {
        return -Math.log(1 - sim.getArrivalRandom().nextDouble()) / ratePerDay;
    }
}
