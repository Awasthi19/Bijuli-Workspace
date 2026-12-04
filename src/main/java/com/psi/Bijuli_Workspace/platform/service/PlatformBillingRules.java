package com.psi.Bijuli_Workspace.platform.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

public final class PlatformBillingRules {
    private PlatformBillingRules() {}

    public static LocalDate date(String bs, LocalDate ad) {
        if (bs != null) {
            if (!bs.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
                throw new IllegalArgumentException("Enter a BS date as YYYY-MM-DD");
            return BSDateConverter.convertBSToADString(bs);
        }
        LocalDate value = ad == null ? LocalDate.now(ZoneId.of("Asia/Kathmandu")) : ad;
        BSDateConverter.convertADToBSString(value);
        return value;
    }

    public static int month(String bs) {
        if (bs == null || !bs.matches("[0-9]{4}-[0-9]{2}"))
            throw new IllegalArgumentException("Enter a BS month as YYYY-MM");
        BSDateConverter.convertBSToADString(bs + "-01");
        return Integer.parseInt(bs.substring(0, 4)) * 12 + Integer.parseInt(bs.substring(5)) - 1;
    }

    public static String monthLabel(int index) {
        return "%04d-%02d".formatted(index / 12, index % 12 + 1);
    }

    public static int months(String from, String to) {
        int count = month(to) - month(from) + 1;
        if (count < 1) throw new IllegalArgumentException("Last hosting month must be on or after the first month");
        return count;
    }

    public static void money(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("999999999999.99")) > 0)
            throw new IllegalArgumentException("Enter a positive NPR amount with at most two decimal places");
    }
}
