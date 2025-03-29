package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.psi.Bijuli_Workspace.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Find by customerNo (exact match), any status
    @Query("SELECT c FROM Customer c WHERE c.customerNo = :customerNo")
    Optional<Customer> findByCustomerNoAnyStatus(@Param("customerNo") String customerNo);
    
    // Find by customerNo (exact match), only active customers
    @Query("SELECT c FROM Customer c WHERE c.customerNo = :customerNo AND c.active = true")
    Optional<Customer> findByCustomerNo(@Param("customerNo") String customerNo);
    
    // Find by name (containing, ignore case), only active customers
    @Query("SELECT c FROM Customer c WHERE (LOWER(c.customersNameEnglish) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(c.customersNameNepali) LIKE LOWER(CONCAT('%', :name, '%'))) AND c.active = true")
    List<Customer> findByCustomersNameContainingIgnoreCase(@Param("name") String name);
    
    // Find by customerNo (containing, ignore case), only active customers
    @Query("SELECT c FROM Customer c WHERE LOWER(c.customerNo) LIKE LOWER(CONCAT('%', :customerNo, '%')) AND c.active = true")
    List<Customer> findByCustomerNoContainingIgnoreCase(@Param("customerNo") String customerNo);

    // Keep these as they are since they already filter by active/inactive
    @Query("SELECT c FROM Customer c WHERE c.active = true")
    List<Customer> findAllActiveCustomers();

    @Query("SELECT c FROM Customer c WHERE c.active = false")
    List<Customer> findAllInactiveCustomers();

    @Query("SELECT c.nibedanDartaNumber FROM Customer c WHERE c.nibedanDartaNumber LIKE :prefix% ORDER BY c.nibedanDartaNumber DESC")
    String findLatestNibedanDartaNumberByPrefix(@Param("prefix") String prefix);

    //find max id
    @Query("SELECT MAX(c.id) FROM Customer c")
    Long findMaxId();
}