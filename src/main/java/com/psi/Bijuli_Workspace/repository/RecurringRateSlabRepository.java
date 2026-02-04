package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.RecurringRateSlab;
import com.psi.Bijuli_Workspace.model.RecurringRates;

@Repository
public interface RecurringRateSlabRepository
                extends JpaRepository<RecurringRateSlab, Long> {

        Optional<RecurringRateSlab> findByRecurringRateAndAmpereRatingAndCustomerType(
                        RecurringRates recurringRate,
                        AmpereRating ampereRating,
                        CustomerType customerType);

        /*
         * ------------------------------
         * Bulk preload for scheduler
         * ------------------------------
         */
        List<RecurringRateSlab> findByRecurringRateIn(List<RecurringRates> recurringRates);

        List<RecurringRateSlab> findByRecurringRateId(Long recurringRateId);
}
