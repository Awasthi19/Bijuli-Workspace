package com.psi.Bijuli_Workspace.config;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.model.BSADMapping;
import com.psi.Bijuli_Workspace.repository.BSADMappingRepository;

@Component
public class DateConverter {

    @Autowired
    private BSADMappingRepository bsadMappingRepository;

    public LocalDate bsToAd(String bsDateStr) {
        String[] parts = bsDateStr.split("-");
        int bsYear = Integer.parseInt(parts[0]);
        int bsMonth = Integer.parseInt(parts[1]);
        int bsDay = Integer.parseInt(parts[2]);
        System.out.println("bsYear: " + bsYear);
        System.out.println("bsMonth: " + bsMonth);

        BSADMapping mapping = bsadMappingRepository.findByBsMonthAndBsYear(bsMonth, bsYear)
                .orElseThrow(() -> new IllegalArgumentException("BSAD Mapping not found"));
        return mapping.getAdMonthStart().plusDays(bsDay - 1);
    }

    public LocalDate[] getAdDateRangeForBsMonth(int bsYear, int bsMonth) {
        BSADMapping current = bsadMappingRepository.findByBsMonthAndBsYear(bsMonth, bsYear)
                .orElseThrow(() -> new IllegalArgumentException("BSAD Mapping not found"));
        LocalDate startDate = current.getAdMonthStart();

        int nextMonth = bsMonth % 12 + 1;
        int nextYear = bsMonth < 12 ? bsYear : bsYear + 1;
        BSADMapping next = bsadMappingRepository.findByBsMonthAndBsYear(nextMonth, nextYear)
                .orElse(null);
        LocalDate endDate = (next != null) ? next.getAdMonthStart().minusDays(1) : startDate.plusDays(29);

        return new LocalDate[]{startDate, endDate};
    }

    public int[] adToBs(LocalDate adDate) {
        BSADMapping mapping = bsadMappingRepository.findFirstByAdMonthStartLessThanEqualOrderByAdMonthStartDesc(adDate)
                .orElse(null);
        if (mapping == null) return null;

        long days = ChronoUnit.DAYS.between(mapping.getAdMonthStart(), adDate);
        return new int[]{(int) (days + 1), mapping.getBsMonth(), mapping.getBsYear()};
    }

    public int getDaysInBsMonth(int bsMonth, int bsYear) {
        LocalDate[] range = getAdDateRangeForBsMonth(bsYear, bsMonth);
        return (int) ChronoUnit.DAYS.between(range[0], range[1]) + 1;
    }

    public int[] bsDateNow() {
        return adToBs(LocalDate.now());
    }
}