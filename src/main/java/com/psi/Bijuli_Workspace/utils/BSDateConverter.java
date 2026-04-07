package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class to convert between Gregorian dates and Bikram Sambat (BS)
 * dates.
 */
public class BSDateConverter {

    // Map of BS year to list of start dates for each month
    private static final Map<Integer, List<LocalDate>> BS_START_DATES = new HashMap<>();

    // Map of BS year to its start date
    private static final Map<Integer, LocalDate> BS_YEAR_START = new HashMap<>();

    // Array of BS month names
    private static final String[] BS_MONTHS = {
            "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
            "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    };

    // Dynamic range variables
    private static final int MIN_BS_YEAR;
    private static final int MAX_BS_YEAR;
    private static final LocalDate SUPPORTED_END_DATE;

    static {
        // Data for BS years (currently 2000 to 2088)
        int[][] startDays = new int[][] {
                { 2000, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 13 },
                { 2001, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2002, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2003, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2004, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 13 },
                { 2005, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2006, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2007, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2008, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 13 },
                { 2009, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2010, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2011, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2012, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 14 },
                { 2013, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2014, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2015, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2016, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 14 },
                { 2017, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2018, 13, 14, 15, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2019, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2020, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2021, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2022, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2023, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2024, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2025, 13, 14, 14, 16, 16, 16, 17, 16, 15, 14, 12, 14 },
                { 2026, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2027, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2028, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2029, 13, 14, 14, 16, 16, 17, 17, 16, 15, 14, 12, 14 },
                { 2030, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2031, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2032, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2033, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2034, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2035, 14, 14, 15, 16, 17, 17, 18, 16, 16, 15, 13, 14 },
                { 2036, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2037, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2038, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2039, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 15 },
                { 2040, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2041, 13, 14, 14, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2042, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2043, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 15 },
                { 2044, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2045, 13, 14, 15, 16, 17, 17, 17, 16, 15, 14, 12, 14 },
                { 2046, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2047, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2048, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2049, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2050, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2051, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2052, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 14 },
                { 2053, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2054, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2055, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2056, 14, 15, 15, 17, 17, 18, 18, 17, 16, 15, 13, 14 },
                { 2057, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2058, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2059, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2060, 14, 15, 15, 17, 18, 18, 18, 17, 16, 15, 13, 14 },
                { 2061, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2062, 14, 15, 15, 16, 17, 17, 18, 16, 16, 14, 13, 14 },
                { 2063, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2064, 14, 15, 15, 17, 18, 18, 18, 17, 16, 15, 13, 14 },
                { 2065, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2066, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 14 },
                { 2067, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2068, 14, 15, 15, 17, 18, 18, 18, 17, 16, 15, 13, 14 },
                { 2069, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2070, 14, 15, 15, 16, 17, 17, 18, 16, 16, 15, 13, 15 },
                { 2071, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2072, 14, 15, 16, 17, 18, 18, 18, 17, 16, 15, 13, 14 },
                { 2073, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 12, 14 },
                { 2074, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2075, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2076, 14, 15, 16, 17, 18, 18, 18, 17, 17, 15, 13, 14 },
                { 2077, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2078, 14, 15, 15, 16, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2079, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2080, 14, 15, 16, 17, 18, 18, 18, 17, 17, 15, 13, 14 },
                { 2081, 13, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2082, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2083, 14, 15, 15, 17, 17, 17, 18, 17, 16, 15, 13, 15 },
                { 2084, 14, 15, 15, 17, 17, 17, 17, 16, 16, 14, 13, 14 },
                { 2085, 13, 14, 15, 16, 17, 16, 17, 16, 16, 14, 13, 15 },
                { 2086, 14, 14, 15, 16, 17, 17, 17, 16, 16, 14, 13, 15 },
                { 2087, 14, 15, 15, 17, 17, 17, 18, 17, 17, 16, 15, 17 },
                { 2088, 16, 16, 16, 18, 19, 18, 19, 18, 18, 16, 15, 16 }
        };

        // Gregorian months corresponding to BS months (Baisakh starts in April)
        int[] gregorianMonths = { 4, 5, 6, 7, 8, 9, 10, 11, 12, 1, 2, 3 };

        for (int[] yearData : startDays) {
            int bsYear = yearData[0];
            int gregorianYear = bsYear - 57; // Approximate conversion
            List<LocalDate> monthStarts = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                int month = gregorianMonths[i];
                int day = yearData[i + 1];
                int year = gregorianYear;
                if (month <= 3) { // Magh, Falgun, Chaitra fall in the next Gregorian year
                    year++;
                }
                monthStarts.add(LocalDate.of(year, month, day));
            }
            BS_START_DATES.put(bsYear, monthStarts);
            BS_YEAR_START.put(bsYear, LocalDate.of(gregorianYear, 4, yearData[1]));
        }

        // Set dynamic range
        MIN_BS_YEAR = startDays[0][0];
        MAX_BS_YEAR = startDays[startDays.length - 1][0];
        int gregorianYearForNextBsYear = (MAX_BS_YEAR - 57) + 1;
        SUPPORTED_END_DATE = LocalDate.of(gregorianYearForNextBsYear, 4, 15);
    }

    /**
     * Converts a Gregorian date to a Bikram Sambat (BS) date.
     */
    public static BSDate convertToBS(int year, int month, int day) {
        LocalDate givenDate = LocalDate.of(year, month, day);
        int bsYear;

        if (givenDate.isBefore(BS_YEAR_START.get(MIN_BS_YEAR))) {
            throw new IllegalArgumentException("Date is before the supported range (BS " + MIN_BS_YEAR + ")");
        } else if (givenDate.isBefore(SUPPORTED_END_DATE)) {
            bsYear = MIN_BS_YEAR;
            for (int y = MIN_BS_YEAR; y <= MAX_BS_YEAR; y++) {
                LocalDate yearStart = BS_YEAR_START.get(y);
                LocalDate nextYearStart = (y < MAX_BS_YEAR) ? BS_YEAR_START.get(y + 1) : SUPPORTED_END_DATE;
                if (!givenDate.isBefore(yearStart) && givenDate.isBefore(nextYearStart)) {
                    bsYear = y;
                    break;
                }
            }
        } else {
            throw new IllegalArgumentException("Date is after the supported range (after BS " + MAX_BS_YEAR + ")");
        }

        List<LocalDate> monthStarts = BS_START_DATES.get(bsYear);
        LocalDate nextBsYearStart = (bsYear < MAX_BS_YEAR) ? BS_YEAR_START.get(bsYear + 1) : SUPPORTED_END_DATE;

        int monthIndex = -1;
        for (int i = 0; i < 12; i++) {
            LocalDate start = monthStarts.get(i);
            LocalDate end = (i < 11) ? monthStarts.get(i + 1) : nextBsYearStart;
            if (!givenDate.isBefore(start) && givenDate.isBefore(end)) {
                monthIndex = i;
                break;
            }
        }

        if (monthIndex == -1) {
            throw new IllegalArgumentException("Date does not fall within any BS month");
        }

        LocalDate monthStart = monthStarts.get(monthIndex);
        long bsDay = ChronoUnit.DAYS.between(monthStart, givenDate) + 1;
        return new BSDate((int) bsDay, monthIndex + 1, bsYear);
    }

    /**
     * Retrieves the current date in Bikram Sambat (BS) format.
     */
    public static BSDate getCurrentBSDate() {
        LocalDate now = LocalDate.now();
        return convertToBS(now.getYear(), now.getMonthValue(), now.getDayOfMonth());
    }

    /**
     * Converts a Bikram Sambat (BS) date to a Gregorian (AD) date.
     */
    public static LocalDate convertToAD(int bsYear, int bsMonth, int bsDay) {
        if (bsYear < MIN_BS_YEAR || bsYear > MAX_BS_YEAR) {
            throw new IllegalArgumentException("BS year must be between " + MIN_BS_YEAR + " and " + MAX_BS_YEAR);
        }
        if (bsMonth < 1 || bsMonth > 12) {
            throw new IllegalArgumentException("BS month must be between 1 and 12");
        }
        List<LocalDate> monthStarts = BS_START_DATES.get(bsYear);
        if (monthStarts == null) {
            throw new IllegalArgumentException("No data for BS year " + bsYear);
        }
        LocalDate startDate = monthStarts.get(bsMonth - 1);
        long daysInMonth;
        LocalDate nextYearStart = (bsYear < MAX_BS_YEAR) ? BS_YEAR_START.get(bsYear + 1) : SUPPORTED_END_DATE;
        if (bsMonth < 12) {
            LocalDate nextMonthStart = monthStarts.get(bsMonth);
            daysInMonth = ChronoUnit.DAYS.between(startDate, nextMonthStart);
        } else { // bsMonth == 12
            daysInMonth = ChronoUnit.DAYS.between(startDate, nextYearStart);
        }
        if (bsDay < 1 || bsDay > daysInMonth) {
            throw new IllegalArgumentException("Invalid BS day: " + bsDay + " for month " + bsMonth + " in year "
                    + bsYear + " which has " + daysInMonth + " days");
        }
        return startDate.plusDays(bsDay - 1);
    }

    public static LocalDate convertBSToADString(String bsDate) {
        try {
            String[] parts = bsDate.split("-");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid BS date format. Expected yyyy-MM-dd");
            }

            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            return convertToAD(year, month, day);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid Bikram Sambat date: " + bsDate, e);
        }
    }

    public static String convertADToBSString(LocalDate adDate) {
        BSDate bsDate = convertToBS(
                adDate.getYear(),
                adDate.getMonthValue(),
                adDate.getDayOfMonth());

        return String.format(
                "%04d-%02d-%02d",
                bsDate.getBsYear(),
                bsDate.getBsMonth(),
                bsDate.getBsDay());
    }

    /**
     * Main method for testing AD to BS conversion with current date.
     */
    public static void main(String[] args) {
        java.time.LocalDate today = java.time.LocalDate.now();
        System.out.println("Today's AD date: " + today);
        BSDate bsDate = convertToBS(today.getYear(), today.getMonthValue(), today.getDayOfMonth());
        System.out.println("Converted to BS: " + bsDate.getBsYear() + "-" + String.format("%02d", bsDate.getBsMonth()) + "-" + String.format("%02d", bsDate.getBsDay()));
    }

}
