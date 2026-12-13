package sasimv2.engine;

import java.time.LocalDate;

public class SimConfig {
    //confimrmed by CAAIO
    public static final int REQUIRED_HOURS = 315; //CAAO rule
    public static final int DUTY_HOURS_PER_DAY = 3;
    public static final double MIN_QPI = 2.5; //for continuing and renewal

    //assumptions
    public long seed = 42;
    public int firstSchoolYear = 2027;
    public int years = 2;
    public int scholarSlots = 199;
    public int applicantsPerCycle = 420;
    public double incomingShare = 0.55;
    public int minNeedLevel = 2;
    public double pExamPass = 0.60;
    public double pDocumentsMissing = 0.08;
    public int waitlistSize = 40;
    public boolean promoteFromWaitlist = true;
    public int officeCount = 30;
    public int slotsPerOffice = 8;
    public boolean saturdayDuty = true;
    public double pAbsent = 0.04;
    public double pLate = 0.08;
    public double gradeDrift = 0.18;
    public double pFailingMark = 0.04;
    public boolean verbose = false;

    //fixed holidays in ph
    public static final int[][] HOLIDAYS = {
            {1, 1}, //new year
            {2, 25}, //edsa
            {4, 9}, //holy thursday
            {4, 10}, //good friday
            {5, 1}, //labor day
            {6, 12}, //philippine independence day
            {8, 21}, //nino day
            {8, 28}, //national heroes day
            {11, 1}, //all saints day
            {11, 2}, //all souls day
            {11, 30}, //bonifacio day
            {12, 8}, //imaculate conception
            {12, 24}, //christmas eve
            {12, 25}, //christmas day
            {12, 30}, //rizal day
            {12, 31} //new year's eve
    };
    //returns true if date is a holiday
    public static boolean isHoliday(LocalDate date) {
        for (int i = 0; i < HOLIDAYS.length; i++) {
            if (date.getMonthValue() == HOLIDAYS[i][0] && date.getDayOfMonth() == HOLIDAYS[i][1]) {
                return true;
            }
        }
        return false;
    }

    //len of duty block in cells(3h = 6cells)
    public int dutyCells() {
        return DUTY_HOURS_PER_DAY * 2;
    }

    //seaprate copy here for experimental runs
    public SimConfig copy() {
        SimConfig c = new SimConfig();
        c.seed = seed;
        c.firstSchoolYear = firstSchoolYear;
        c.years = years;
        c.scholarSlots = scholarSlots;
        c.applicantsPerCycle = applicantsPerCycle;
        c.incomingShare = incomingShare;
        c.minNeedLevel = minNeedLevel;
        c.pExamPass = pExamPass;
        c.pDocumentsMissing = pDocumentsMissing;
        c.waitlistSize = waitlistSize;
        c.promoteFromWaitlist = promoteFromWaitlist;
        c.officeCount = officeCount;
        c.slotsPerOffice = slotsPerOffice;
        c.saturdayDuty = saturdayDuty;
        c.pAbsent = pAbsent;
        c.pLate = pLate;
        c.gradeDrift = gradeDrift;
        c.pFailingMark = pFailingMark;
        c.verbose = verbose;
        return c;
    }


}

