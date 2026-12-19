package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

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

       @Query("SELECT c FROM Customer c WHERE c.active = true AND c.zone.id = :zoneId")
       List<Customer> findAllActiveCustomersByZoneId(@Param("zoneId") Long zoneId);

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

       @Lock(LockModeType.PESSIMISTIC_WRITE)
       @Query("SELECT c FROM Customer c WHERE c.id = :id")
       Optional<Customer> findByIdForUpdate(@Param("id") Long id);

       @Lock(LockModeType.PESSIMISTIC_WRITE)
       @Query("SELECT c FROM Customer c WHERE c.customerNo = :customerNo")
       Optional<Customer> findByCustomerNoForUpdate(@Param("customerNo") String customerNo);

       // find customers by ids
       @Query("SELECT c FROM Customer c WHERE c.id IN :ids")
       List<Customer> findCustomersByIds(@Param("ids") List<Long> ids);

       /**
        * Unified customer list with all fields, ledger balance, and current reading.
        * Supports filtering by status, gender, customerNo, mobile; sorting by customerNo or balance.
        */
       @Query(value = """
                     SELECT
                         c.id,
                         c.customer_no,
                         c.customers_name_english,
                         c.customers_name_nepali,
                         c.nibedan_darta_number,
                         c.registration_date,
                         c.gender,
                         c.spouse_name,
                         c.father_name,
                         c.grand_father_name,
                         c.dob,
                         c.citizenship_no,
                         c.citizenship_issue_date,
                         c.citizenship_issue_district,
                         c.address_english,
                         c.address_nepali,
                         c.marga,
                         c.mobile_number,
                         c.number_of_consumers,
                         ct.id AS customer_type_id,
                         ct.customer_type_name,
                         ar.id AS ampere_rating_id,
                         ar.ampere_rating,
                         t.id AS transformer_id,
                         t.transformer_name,
                         z.id AS zone_id,
                         z.zone_name,
                         c.meter_serial,
                         c.meter_initial_reading,
                         c.active,
                         COALESCE(le.balance, 0) AS ledger_balance,
                         CAST(COALESCE(mrc_latest.reading, c.meter_initial_reading, 0) AS NUMERIC) AS current_reading,
                         c.pan_number
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     LEFT JOIN transformer t ON c.transformer_id = t.id
                     LEFT JOIN zone z ON c.zone_id = z.id
                     LEFT JOIN (
                         SELECT DISTINCT ON (customer_id) customer_id, balance
                         FROM ledger_entry
                         ORDER BY customer_id, id DESC
                     ) le ON le.customer_id = c.id
                     LEFT JOIN (
                         SELECT DISTINCT ON (ch.customer_id) ch.customer_id, mrc.reading
                         FROM charge ch
                         JOIN meter_reading_charge mrc ON mrc.id = ch.id
                         WHERE ch.cancelled = false
                         ORDER BY ch.customer_id, ch.id DESC
                     ) mrc_latest ON mrc_latest.customer_id = c.id
                     WHERE (cast(:active as boolean) IS NULL OR c.active = cast(:active as boolean))
                       AND (cast(:gender as varchar) IS NULL OR LOWER(c.gender) = LOWER(:gender))
                       AND (cast(:customerTypeId as bigint) IS NULL OR ct.id = cast(:customerTypeId as bigint))
                       AND (cast(:ampereRatingId as bigint) IS NULL OR ar.id = cast(:ampereRatingId as bigint))
                       AND (cast(:transformerId as bigint) IS NULL OR t.id = cast(:transformerId as bigint))
                       AND (cast(:zoneId as bigint) IS NULL OR z.id = cast(:zoneId as bigint))
                       AND (cast(:cno as varchar) IS NULL OR c.customer_no LIKE CONCAT('C-', '%', :cno, '%'))
                       AND (cast(:mobile as varchar) IS NULL OR c.mobile_number LIKE CONCAT('%', :mobile, '%'))
                       AND (cast(:cnoList as varchar) IS NULL OR c.customer_no = ANY(string_to_array(cast(:cnoList as varchar), ',')))
                       AND (cast(:cnameList as varchar) IS NULL OR EXISTS (
                           SELECT 1 FROM unnest(string_to_array(cast(:cnameList as varchar), ',')) AS nm
                           WHERE LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', TRIM(nm), '%'))
                              OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', TRIM(nm), '%'))
                       ))
                       AND (cast(:cnoFrom as integer) IS NULL OR CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) >= cast(:cnoFrom as integer))
                       AND (cast(:cnoTo as integer) IS NULL OR CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) <= cast(:cnoTo as integer))
                     ORDER BY
                         CASE WHEN :sortField = 'totalDue' AND :sortDir = 'desc' THEN COALESCE(le.balance, 0) END DESC NULLS LAST,
                         CASE WHEN :sortField = 'totalDue' AND :sortDir = 'asc'  THEN COALESCE(le.balance, 0) END ASC  NULLS LAST,
                         CASE WHEN :sortField = 'transformer.transformerName' AND :sortDir = 'desc' THEN t.transformer_name END DESC NULLS LAST,
                         CASE WHEN :sortField = 'transformer.transformerName' AND :sortDir = 'asc'  THEN t.transformer_name END ASC  NULLS LAST,
                         CASE WHEN :sortField = 'zone.zoneName' AND :sortDir = 'desc' THEN z.zone_name END DESC NULLS LAST,
                         CASE WHEN :sortField = 'zone.zoneName' AND :sortDir = 'asc'  THEN z.zone_name END ASC  NULLS LAST,
                         CASE WHEN :sortField = 'customerNo' AND :sortDir = 'desc' THEN CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) END DESC NULLS LAST,
                         CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) ASC
                     """,
                     countQuery = """
                     SELECT COUNT(*)
                     FROM customer c
                     JOIN customer_type ct ON c.customer_type_id = ct.id
                     JOIN ampere_rating ar ON c.ampere_rating_id = ar.id
                     LEFT JOIN transformer t ON c.transformer_id = t.id
                     LEFT JOIN zone z ON c.zone_id = z.id
                     WHERE (cast(:active as boolean) IS NULL OR c.active = cast(:active as boolean))
                       AND (cast(:gender as varchar) IS NULL OR LOWER(c.gender) = LOWER(:gender))
                       AND (cast(:customerTypeId as bigint) IS NULL OR ct.id = cast(:customerTypeId as bigint))
                       AND (cast(:ampereRatingId as bigint) IS NULL OR ar.id = cast(:ampereRatingId as bigint))
                       AND (cast(:transformerId as bigint) IS NULL OR t.id = cast(:transformerId as bigint))
                       AND (cast(:zoneId as bigint) IS NULL OR z.id = cast(:zoneId as bigint))
                       AND (cast(:cno as varchar) IS NULL OR c.customer_no LIKE CONCAT('C-', '%', :cno, '%'))
                       AND (cast(:mobile as varchar) IS NULL OR c.mobile_number LIKE CONCAT('%', :mobile, '%'))
                       AND (cast(:cnoList as varchar) IS NULL OR c.customer_no = ANY(string_to_array(cast(:cnoList as varchar), ',')))
                       AND (cast(:cnameList as varchar) IS NULL OR EXISTS (
                           SELECT 1 FROM unnest(string_to_array(cast(:cnameList as varchar), ',')) AS nm
                           WHERE LOWER(c.customers_name_english) LIKE LOWER(CONCAT('%', TRIM(nm), '%'))
                              OR LOWER(c.customers_name_nepali) LIKE LOWER(CONCAT('%', TRIM(nm), '%'))
                       ))
                       AND (cast(:cnoFrom as integer) IS NULL OR CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) >= cast(:cnoFrom as integer))
                       AND (cast(:cnoTo as integer) IS NULL OR CAST(SUBSTRING(c.customer_no FROM 3) AS INTEGER) <= cast(:cnoTo as integer))
                     """,
                     nativeQuery = true)
       Page<Object[]> findCustomersWithFullDetails(
                     @Param("active") Boolean active,
                     @Param("gender") String gender,
                     @Param("customerTypeId") Long customerTypeId,
                     @Param("ampereRatingId") Long ampereRatingId,
                     @Param("transformerId") Long transformerId,
                     @Param("zoneId") Long zoneId,
                     @Param("cno") String cno,
                     @Param("mobile") String mobile,
                     @Param("sortField") String sortField,
                     @Param("sortDir") String sortDir,
                     @Param("cnoList") String cnoList,
                     @Param("cnameList") String cnameList,
                     @Param("cnoFrom") Integer cnoFrom,
                     @Param("cnoTo") Integer cnoTo,
                     Pageable pageable);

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
