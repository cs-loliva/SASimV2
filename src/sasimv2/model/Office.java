package sasimv2.model;

/*
host office or dept, will have opening hours & fixed number of slots for scholars. 

hours are in timetable cells
*/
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
/*
office shed check on every mweekday (m-f), student must have freeblock of dutycell inside office hours.
*/
    public boolean fitsWeekdays(Timetable t, int dutyCells) {
        for (int day = 0; day < 5; day++) {
            if (firstFreeBlock(t, day, dutyCells) < 0) {
                return false;
            }
        }
        return true;
    }
    /*
    true if student has available block on saturdays
    */
    public boolean fitsSaturday(Timetable t, int dutyCells) {
        return firstFreeBlock(t, 5, dutyCells) >= 0;
    }
    /*
    earliest free block of dutycells inside office hours, -1 if none
    */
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
