package com.psi.Bijuli_Workspace.accounting.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;

@Repository
public interface AccountOpeningBalanceRepository
                extends JpaRepository<AccountOpeningBalance, Long> {

        Optional<AccountOpeningBalance> findByAccountAndFinancialYear(
                        Account account, FinancialYear financialYear);

        boolean existsByAccountIdAndFinancialYearId(Long accountId, Long financialYearId);

        boolean existsByAccountId(Long accountId);

        Optional<AccountOpeningBalance> findByAccountIdAndFinancialYearId(Long accountId, Long financialYearId);

        List<AccountOpeningBalance> findByFinancialYearId(Long financialYearId);
}
