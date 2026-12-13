package sasimv2.model;

/*
synthetic student (RA10173)
private fields only changes throuhg methods (encapsulation)
*/
public class Student {
    private String id;
    private boolean incoming; //true if freshman
    private int needLevel; //1(low)-5
    private Timetable timetable;
    private double qpi;
    private boolean hasFailingMark;

    public Student(String id, boolean incoming, int needLevel, Timetable timetable, double qpi, boolean hasFailingMark) {
        this.id = id;
        this.incoming = incoming;
        this.needLevel = needLevel;
        this.timetable = timetable;
        this.qpi = qpi;
        this.hasFailingMark = hasFailingMark;
    }
    /*
    caao rule for continuing students:
    qpi at least 2.5
    no f/af/inc marks
    */
    public boolean meetsAcademicStanding(double minQpi){
        return qpi >= minQPi && !hasFailingMark;
    }
    /*
    new grades at end of sem
    */
    public void updateGrades(double newQpi, boolean failingMark) {
        this.qpi = newQpi;
        this.hasFailingMark = failingMark;
    }

    public String getId() {
        return id;
    }

    public boolean isIncoming() {
        return incoming;
    }

    public int getNeedLevel() {
        return needLevel;
    }

    public double getQpi() {
        return qpi;
    }

    public boolean hasFailingMark() {
        return hasFailingMark;
    }

    public Timetable getTimetable() {
        return timetable;
    }
}
