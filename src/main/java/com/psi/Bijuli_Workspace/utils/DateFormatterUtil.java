package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateFormatterUtil {

        public static String formatToBSWithTime(LocalDateTime dateTime) {
                if (dateTime == null)
                        return null;

                BSDate bsDate = BSDateConverter.convertToBS(
                                dateTime.getYear(),
                                dateTime.getMonthValue(),
                                dateTime.getDayOfMonth());

                String time = dateTime.atZone(ZoneId.of("Asia/Kathmandu"))
                                .format(DateTimeFormatter.ofPattern("hh:mm:ss a"));

                return String.format("%d/%02d/%02d %s",
                                bsDate.getBsYear(),
                                bsDate.getBsMonth(),
                                bsDate.getBsDay(),
                                time);
        }

}
        