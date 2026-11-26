package com.psi.Bijuli_Workspace.accounting.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.model.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

       Optional<Account> findByCode(String code);

       boolean existsByCode(String code);

       boolean existsByCodeAndIdNot(String code, Long id);

       List<Account> findByType(AccountType type);

       List<Account> findByActiveTrue();

       List<Account> findByTypeAndActiveTrue(AccountType type);

       @Query("SELECT a FROM Account a WHERE " +
                     "LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                     "LOWER(a.code) LIKE LOWER(CONCAT('%', :search, '%'))")
       List<Account> searchAccounts(@Param("search") String search);

       @Query("SELECT a FROM Account a WHERE a.type = :type AND " +
                     "(LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                     "LOWER(a.code) LIKE LOWER(CONCAT('%', :search, '%')))")
       List<Account> searchAccountsByType(@Param("type") AccountType type,
                     @Param("search") String search);

       List<Account> findByTypeOrderByCodeAsc(AccountType type);

}
