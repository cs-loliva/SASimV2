package sasimv2.engine;

import java.time.LocalDate;

public abstract class Event implements Comparable<Event>{
    private LocalDate date;
    private int priority;
    private long order; // set by Simulation.schedule()
    
    protected Event(LocalDate date, int priority) {
        this.date = date;
        this.priority = priority;
    }

    public abstract void process(Simulation sim);

    //sort by date -> priority -> insert order
    @Override
    public int compareTo(Event other) {
        int c = date.compareTo(other.date);
        if (c != 0) {
            return c;
        }
        c = Integer.compare(priority, other.priority);
        if (c != 0) {
            return c;
        }
        return Long.compare(order, other.order);
    }

    public LocalDate getDate() {
        return date;
    }

    void setOrder(long order) {
        this.order = order;
    }
}
