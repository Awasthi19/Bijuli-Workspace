package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;

@Repository
public interface PenaltyChargeRepository extends JpaRepository<PenaltyCharge, Long> {
    List<PenaltyCharge> findByDiscount(Discount discount);
    List<PenaltyCharge> findByReceiptNumberAndSourceCharge(
            ReceiptNumber receiptNumber,
            Charge sourceCharge);
    
    // find by source charge
    List<PenaltyCharge> findBySourceCharge(Charge sourceCharge);

}
