package sasimv2.model;

public class Office {
    private String name;
    private int openCell;
    private int closeCell;
    private int capacity;
    private int filled = 0;

    public Office(String name, int openCell, int closeCell, int capacity) {
        this.name = name;
        this.openCell = openCell;
        this.closeCell = closeCell;
        this.capacity = capacity;
    }

    public boolean hasRoom() {
        return filled < capacity;
    }

    public boolean fitsWeekdays(Timetable t, int dutyCells) {
        for (int day = 0; day < 5; day++) {
            if (firstFreeBlock(t, day, dutyCells) < 0) {
                return false;
            }
        }
        return true;
    }
    public boolean fitsSaturday(Timetable t, int dutyCells) {
        return firstFreeBlock(t, 5, dutyCells) >= 0;
    }

    public int firstFreeBlock(Timetable t, int day, int dutyCells) {
        for (int start = openCell; start + dutyCells <= closeCell; start++) {
            if (t.isFree(day, start, dutyCells)) {
                return start;
            }
        }
        return -1;
    }

    public void takeSlot() {
        if (!hasRoom()) {
            throw new IllegalStateException(name + " is full");
        }
        filled++;
        }

        public void releaseSlot() {
            if (filled > 0) {
            filled--;
        }   
    }

    public String getName() {
        return name;
    }

    public int getOpenCell() {
        return openCell;
    }

    public int getCloseCell() {
        return closeCell;
    }

    public int getCapacity() {
        return capacity;
    }
}
