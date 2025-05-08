package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;

/**
 * Repository interface for managing Rate entities.
 */
@Repository
public interface RateRepository extends JpaRepository<Rate, Long> {

        /**
         * Finds all rates of a specific rate type.
         * 
         * @param rateType The type of rate to retrieve.
         * @return A list of rates matching the rate type.
         */
        List<Rate> findByRateType(RateType rateType);

        /**
         * Finds all rates applicable to a specific customer type.
         * 
         * @param customerType The customer type to filter by.
         * @return A list of rates for the specified customer type.
         */
        List<Rate> findByCustomerType(CustomerType customerType);

        /**
         * Finds all rates of a specific rate type and customer type.
         * 
         * @param rateType     The type of rate.
         * @param customerType The customer type.
         * @return A list of rates matching both rate type and customer type.
         */
        List<Rate> findByRateTypeAndCustomerType(RateType rateType, CustomerType customerType);

        /**
         * Finds all rates of a specific rate type, ordered by minThreshold ascending.
         * 
         * @param rateType The type of rate.
         * @return A list of rates ordered by minThreshold.
         */
        List<Rate> findByRateTypeOrderByMinThresholdAsc(RateType rateType);

        /**
         * Finds all rates of a specific rate type, ordered by maxThreshold ascending.
         * 
         * @param rateType The type of rate.
         * @return A list of rates ordered by maxThreshold.
         */
        List<Rate> findByRateTypeAndCustomerTypeAndAmpereRatingOrderByMinThresholdAsc(RateType rateType,
                        CustomerType customerType, AmpereRating ampereRatingId);

        List<Rate> findByRateTypeAndCustomerTypeAndAmpereRatingIsNullOrderByMinThresholdAsc(
                        RateType rateType, CustomerType customerType);

        List<Rate> findByRateTypeAndCustomerTypeIsNullAndAmpereRatingIsNullOrderByMinThresholdAsc(
                        RateType rateType);

        List<Rate> findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType rateType,
                        CustomerType customerType);

        @Query("SELECT r FROM Rate r WHERE r.rateType = :rateType AND r.customerType IS NULL ORDER BY r.minThreshold ASC")
        List<Rate> getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(@Param("rateType") RateType rateType);

}
