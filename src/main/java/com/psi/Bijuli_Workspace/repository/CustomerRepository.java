package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

       // Find by customerNo (exact match), any status
       @Query("SELECT c FROM Customer c WHERE c.customerNo = :customerNo")
       Optional<Customer> findByCustomerNoAnyStatus(@Param("customerNo") String customerNo);

       // Find by customerNo (exact match), only active customers
       @Query("SELECT c FROM Customer c WHERE c.customerNo = :customerNo")
       Optional<Customer> findByCustomerNo(@Param("customerNo") String customerNo);

       // Find all customers with active status
       @Query("SELECT c FROM Customer c WHERE c.active = :activeStatus")
       List<Customer> findAllByActiveStatus(@Param("activeStatus") boolean activeStatus);

       // Find by customerName (containing, ignore case), only active customers,
       @Query(value = """
                     SELECT c.id, c.customer_no, c.customers_name_english,
                            c.address_english, c.mobile_number,
                            ct.id, ct.customer_type_name,
                            ar.id, ar.ampere_rating,
                            c.active
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     WHERE (
                         LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', :customerName, '%'))
                         OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', :customerName, '%'))
                     )
                     """, countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     WHERE (
                         LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', :customerName, '%'))
                         OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', :customerName, '%'))
                     )
                     """, nativeQuery = true)
       Page<Object[]> findCustomersByCustomerName(
                     @Param("customerName") String customerName,
                     Pageable pageable);

       @Query(value = """
                     SELECT c.id, c.customer_no, c.customers_name_english,
                            c.address_english, c.mobile_number,
                            ct.id, ct.customer_type_name,
                            ar.id, ar.ampere_rating,
                            c.active
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     WHERE c.customer_no LIKE CONCAT('C-', '%', :customerNo, '%')
                     ORDER BY CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER)
                     """, countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     WHERE c.customer_no LIKE CONCAT('C-', '%', :customerNo, '%')
                     """, nativeQuery = true)
       Page<Object[]> findCustomersByCustomerNo(
                     @Param("customerNo") String customerNo,
                     Pageable pageable);

       @Query(value = """
                     SELECT c.id, c.customer_no, c.customers_name_english,
                            c.address_english, c.mobile_number,
                            ct.id, ct.customer_type_name,
                            ar.id, ar.ampere_rating, 
                            c.active
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     WHERE c.active = true
                     ORDER BY CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER)
                     """, countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     WHERE c.active = true
                     """, nativeQuery = true)
       Page<Object[]> findAllActiveCustomers(Pageable pageable);

       @Query(value = """
                     SELECT c.id, c.customer_no, c.customers_name_english,
                            c.address_english, c.mobile_number,
                            ct.id, ct.customer_type_name,
                            ar.id, ar.ampere_rating,
                            c.active
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     WHERE (
                         LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', :customerName, '%'))
                         OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', :customerName, '%'))
                     )
                     """, countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     WHERE (
                         LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', :customerName, '%'))
                         OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', :customerName, '%'))
                     )
                     """, nativeQuery = true)
       Page<Object[]> findCustomersByCustomerNameWithAnyStatus(
                     @Param("customerName") String customerName,
                     Pageable pageable);

       @Query(value = """
                     SELECT c.id, c.customer_no, c.customers_name_english,
                            c.address_english, c.mobile_number,
                            ct.id, ct.customer_type_name,
                            ar.id, ar.ampere_rating,
                            c.active
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     WHERE c.customer_no LIKE CONCAT('C-', '%', :customerNo, '%')
                     ORDER BY CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER)
                     """, countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     WHERE c.customer_no LIKE CONCAT('C-', '%', :customerNo, '%')
                     """, nativeQuery = true)
       Page<Object[]> findCustomersByCustomerNoWithAnyStatus(
                     @Param("customerNo") String customerNo,
                     Pageable pageable);

       // findCustomerByCustomerNameFullData that return Customer model
       @Query("SELECT c FROM Customer c " +
                     "WHERE c.customerNo LIKE CONCAT('C-', '%', :customerNo, '%') " +
                     "AND c.active = true " +
                     "ORDER BY CAST(SUBSTRING(c.customerNo, 3) AS INTEGER)")
       Page<Customer> findCustomerByCustomerNoFullData(
                     @Param("customerNo") String customerNo,
                     Pageable pageable);

       // findCustomerByCustomerNoFullData that return Customer model
       @Query("SELECT c FROM Customer c WHERE (" +
                     "LOWER(c.customersNameEnglish) LIKE LOWER(CONCAT('%', :customerName, '%')) " +
                     "OR LOWER(c.customersNameNepali) LIKE LOWER(CONCAT('%', :customerName, '%'))" +
                     ") AND c.active = true" +
                     " ORDER BY CAST(SUBSTRING(c.customerNo, 3) AS INTEGER)")
       Page<Customer> findCustomerByCustomerNameFullData(
                     @Param("customerName") String customerName,
                     Pageable pageable);

       // Keep these as they are since they already filter by active/inactive
       @Query("SELECT c FROM Customer c WHERE c.active = true")
       List<Customer> findAllActiveCustomers();

       @Query("SELECT c FROM Customer c WHERE c.active = false")
       List<Customer> findAllInactiveCustomers();

       @Query("SELECT MAX(c.nibedanDartaNumber) FROM Customer c WHERE c.nibedanDartaNumber LIKE :prefix%")
       String findLatestNibedanDartaNumberByPrefix(@Param("prefix") String prefix);

       // find max id
       @Query("SELECT MAX(c.id) FROM Customer c")
       Long findMaxId();

       @Query(value = "SELECT customer_no FROM customer ORDER BY customer_no DESC LIMIT 1", nativeQuery = true)
       String findLatestCustomerNo();

       @Query(value = "SELECT * FROM customer WHERE CAST(SUBSTRING(customer_no FROM 3) AS INTEGER) = :searchNumberInt", nativeQuery = true)
       Optional<Customer> findByCustomerNoNumeric(@Param("searchNumberInt") Long searchNumberInt);

       // find customers by ids
       @Query("SELECT c FROM Customer c WHERE c.id IN :ids")
       List<Customer> findCustomersByIds(@Param("ids") List<Long> ids);

       /**
        * Fetch all customers with their relationships in ONE query using JOIN FETCH
        * This eliminates N+1 queries for ampere_rating and customer_type
        */
       @Query("SELECT DISTINCT c FROM Customer c " +
                     "LEFT JOIN FETCH c.ampereRating " +
                     "LEFT JOIN FETCH c.customerType " +
                     "WHERE c.id IN :customerIds")
       List<Customer> findAllByIdWithRelations(@Param("customerIds") List<Long> customerIds);
}