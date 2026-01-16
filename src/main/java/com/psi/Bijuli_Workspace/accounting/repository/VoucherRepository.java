package com.psi.Bijuli_Workspace.accounting.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.Voucher;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByVoucherNo(String voucherNo);

    boolean existsByVoucherNo(String voucherNo);

    List<Voucher> findByStatus(VoucherStatus status);

    List<Voucher> findByVoucherDateBetween(LocalDate startDate, LocalDate endDate);

    List<Voucher> findByStatusAndVoucherDateBetween(
            VoucherStatus status,
            LocalDate startDate,
            LocalDate endDate);

    @Query("SELECT v FROM Voucher v WHERE " +
            "LOWER(v.voucherNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Voucher> searchVouchers(@Param("search") String search);

    @Query("""
            SELECT COALESCE(
                MAX(
                    CAST(
                        SUBSTRING(v.voucherNo, LENGTH(:prefix) + 1) AS integer
                    )
                ),
                0
            )
            FROM Voucher v
            WHERE v.voucherNo LIKE CONCAT(:prefix, '%')
            """)
    Integer findMaxVoucherNumber(@Param("prefix") String prefix);

    @Query("""
                SELECT v FROM Voucher v
                WHERE v.financialYear.id = :financialYearId
                  AND v.status = :status
                  AND (
                      LOWER(v.voucherNo) LIKE LOWER(CONCAT('%', :search, '%'))
                      OR LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))
                  )
            """)
    List<Voucher> searchVouchers(
            @Param("financialYearId") Long financialYearId,
            @Param("status") VoucherStatus status,
            @Param("search") String search);

    List<Voucher> findByFinancialYearId(Long financialYearId);

    List<Voucher> findByStatusAndFinancialYearId(
            VoucherStatus status,
            Long financialYearId);

}
