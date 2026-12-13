package sasimv2.model;

public class Timetable {
    public static final int DAYS = 6; //mon-sat
    public static final int CELLS = 24; //0700-1900 in halfhour steps
    public static final int FIRST_HOUR = 7;

    private boolean[][] busy = new boolean [DAYS][CELLS];

    public boolean
}
