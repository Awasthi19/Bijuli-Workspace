package com.psi.Bijuli_Workspace.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;

public interface PenaltyChargeRepository extends JpaRepository<PenaltyCharge, Long> {
    List<PenaltyCharge> findByReceiptNumberAndMeterReadingCharge(String receiptNumber, MeterReadingCharge meterReadingCharge);
    List<PenaltyCharge> findByMeterReadingCharge(MeterReadingCharge meterReadingCharge);
}