package com.psi.Bijuli_Workspace.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;

@Repository
public interface PenaltyChargeRepository extends JpaRepository<PenaltyCharge, Long> {
    List<PenaltyCharge> findByReceiptNumberAndMeterReadingCharge(ReceiptNumber receiptNumber, MeterReadingCharge meterReadingCharge);
    List<PenaltyCharge> findByMeterReadingCharge(MeterReadingCharge meterReadingCharge);
}