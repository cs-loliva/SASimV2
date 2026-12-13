package sasimv2.model;

/*
student's weekly schedule as a grid of cells (halfhour steps) for each day of the week
rows are days
columns are cells
cell is true when student has class
*/
public class Timetable {
    public static final int DAYS = 6; //mon-sat
    public static final int CELLS = 24; //0700-1900 in halfhour steps
    public static final int FIRST_HOUR = 7;

    private boolean[][] busy = new boolean [DAYS][CELLS];
    /*
    marks class block, return false withno changes it overlaps another class
    */
    public boolean addClass(int day, int startCell, int lengthCells) {
        if (startCell < 0 || startCell + lengthCells > CELLS) {
            return false;
        }
        for (int  c = startCell; c < startCell + lengthCells; c++) {
            if (busy[day][c]) {
                return false;
            }
        }
        for (int c = startCell; c < startCell + lengthCells; c++) {
            busy[day][c] = true;
        }
        return true; 
    }
    /*
    true if student has no class anywhere in startcell, startcell + lengthcells on day
    */
    public boolean isFree(int day, int startCell, int lengthCells) {
        if (startCell < 0 || startCell + lengthCells > CELLS) {
            return false;
        }
        for (int c = startCell; c < startCell + lengthCells; c++) {
            if (busy[day][c]) {
                return false;
            }
        }
        return true;
    }

    /*converts cell index to clock time*/
    public static String label(int cell) {
        int minutes = FIRST_HOUR * 60 + cell* 30;
        return String.format("%d:%02d", minutes /60, minutes % 60);
    }
}
