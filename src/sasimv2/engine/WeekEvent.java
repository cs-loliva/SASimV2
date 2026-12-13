package sasimv2.engine;

import sasimv2.model.Scholar;

import java.time.LocalDate;

//one week of a semester: placement tries, then the daily duty hours (DTR)
public class WeekEvent extends Event {
    private LocalDate semesterStart;
    private LocalDate semesterEnd;

    public WeekEvent(LocalDate monday, LocalDate semesterStart, LocalDate semesterEnd) {
        super(monday, 4); //priority 4
        this.semesterStart = semesterStart;
        this.semesterEnd = semesterEnd;
    }

    @Override
    public void process(Simulation sim) {
        int placed = sim.tryPlacements(getDate());
        if (placed > 0) {
            sim.say(String.format("%s  %d scholars placed in offices", getDate(), placed));
        }

        SimConfig cfg = sim.getConfig();
        int activeCount = 0;

        for (Scholar s : sim.getScholars()) {
            if (!s.isActive()) {
                continue; //no office, or terminated
            }

            activeCount++;
            //0 = monday ... 5 = saturday
            for (int i = 0; i < 6; i++) {
                if (i == 5 && !s.worksSaturday()) {
                    continue;
                }

                LocalDate day = getDate().plusDays(i);
                if (day.isBefore(semesterStart) || day.isAfter(semesterEnd)) {
                    continue;
                }
                if (day.isBefore(s.getPlacedOn())) {
                    continue;
                }
                if (SimConfig.isHoliday(day)) {
                    continue;
                }
                s.addHours(sim.attendanceHours());
            }
        }

        boolean inSemester = !getDate().isBefore(semesterStart) && !getDate().isAfter(semesterEnd);

        if (inSemester) {
            sim.getRecorder().slotSample(activeCount, cfg.scholarSlots);
        }
    }
}