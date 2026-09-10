package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.CustomerFullDetailDTO;
import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.dto.MeterInfo;
import com.psi.Bijuli_Workspace.dto.SearchResponseCustomerDetailDTO;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.TransformerRepository;
import com.psi.Bijuli_Workspace.repository.ZoneRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;

import jakarta.transaction.Transactional;

@Service
public class CustomerService {

        private final CustomerRepository customerRepository;
        private final CustomerTypeRepository customerTypeRepository;
        private final AmpereRatingRepository ampereRatingRepository;
        private final TransformerRepository transformerRepository;
        private final ZoneRepository zoneRepository;
        private final NumberGenerator numberGenerator;
        private final MeterReadingChargeRepository meterReadingChargeRepository;
        private final ChargeRepository chargeRepository;
        private final LedgerUtils ledgerUtils;

        public CustomerService(
                        CustomerRepository customerRepository,
                        CustomerTypeRepository customerTypeRepository,
                        AmpereRatingRepository ampereRatingRepository,
                        TransformerRepository transformerRepository,
                        ZoneRepository zoneRepository,
                        NumberGenerator numberGenerator,
                        MeterReadingChargeRepository meterReadingChargeRepository,
                        ChargeRepository chargeRepository,
                        LedgerUtils ledgerUtils) {

                this.customerRepository = customerRepository;
                this.customerTypeRepository = customerTypeRepository;
                this.ampereRatingRepository = ampereRatingRepository;
                this.transformerRepository = transformerRepository;
                this.zoneRepository = zoneRepository;
                this.numberGenerator = numberGenerator;
                this.meterReadingChargeRepository = meterReadingChargeRepository;
                this.chargeRepository = chargeRepository;
                this.ledgerUtils = ledgerUtils;
        }

        /*
         * Register a new Customer
         */

        @Transactional
        public Customer registerCustomer(CustomerRequest request) {
                Customer customer = new Customer();

                // Always generate customer number and Nibedan Darta number
                String customerNumber = numberGenerator.generateCustomerNumber();
                String nibedanDartaNumber = numberGenerator.generateNibedanDartaNumber();

                customer.setCustomerNo(customerNumber);
                customer.setNibedanDartaNumber(nibedanDartaNumber);

                // Required fields
                customer.setRegistrationDate(request.getRegistrationDate());
                customer.setCustomersNameEnglish(request.getCustomerNameEnglish());
                customer.setCustomersNameNepali(request.getCustomerNameNepali());
                if (request.getCustomerTypeId() == null) {
                        throw new IllegalArgumentException("Customer Type is required");
                }
                CustomerType customerType = customerTypeRepository
                                .findById(request.getCustomerTypeId())
                                .orElseThrow(
                                                () -> new IllegalArgumentException("Invalid Customer Type ID: "
                                                                + request.getCustomerTypeId()));
                customer.setCustomerType(customerType);

                if (request.getAmpereRatingId() == null) {
                        throw new IllegalArgumentException("Ampere Rating is required");
                }
                AmpereRating ampereRating = ampereRatingRepository
                                .findById(request.getAmpereRatingId())
                                .orElseThrow(
                                                () -> new IllegalArgumentException("Invalid Ampere Rating ID: "
                                                                + request.getAmpereRatingId()));
                customer.setAmpereRating(ampereRating);

                BigDecimal meterInitialReading = request.getMeterInitialReading() != null
                                && !request.getMeterInitialReading().isEmpty()
                                                ? new BigDecimal(request.getMeterInitialReading())
                                                : BigDecimal.ZERO;
                customer.setMeterInitialReading(meterInitialReading);

                // Optional fields: only set if provided
                if (request.getTransformerId() != null) {
                        transformerRepository.findById(request.getTransformerId())
                                        .ifPresent(customer::setTransformer);
                }
                if (request.getZoneId() != null) {
                        zoneRepository.findById(request.getZoneId())
                                        .ifPresent(customer::setZone);
                }
                customer.setMeterSerial(request.getMeterSerial());
                if (request.getCitizenshipNumber() != null && !request.getCitizenshipNumber().isEmpty()) {
                        customer.setCitizenshipNo(request.getCitizenshipNumber());
                }
                if (request.getCitizenshipIssueDate() != null && !request.getCitizenshipIssueDate().isBlank()) {
                        customer.setCitizenshipIssueDate(request.getCitizenshipIssueDate());
                }
                if (request.getCitizenshipIssueDistrict() != null && !request.getCitizenshipIssueDistrict().isEmpty()) {
                        customer.setCitizenshipIssueDistrict(request.getCitizenshipIssueDistrict());
                }
                if (request.getPanNumber() != null && !request.getPanNumber().isEmpty()) {
                        customer.setPanNumber(request.getPanNumber());
                }
                if (request.getAddressEnglish() != null && !request.getAddressEnglish().isEmpty()) {
                        customer.setAddressEnglish(request.getAddressEnglish());
                }
                if (request.getAddressNepali() != null && !request.getAddressNepali().isEmpty()) {
                        customer.setAddressNepali(request.getAddressNepali());
                }
                if (request.getMarga() != null && !request.getMarga().isEmpty()) {
                        customer.setMarga(request.getMarga());
                }
                if (request.getMobileNumber() != null && !request.getMobileNumber().isEmpty()) {
                        customer.setMobileNumber(request.getMobileNumber());
                }
                if (request.getNumberOfConsumers() != null && !request.getNumberOfConsumers().isEmpty()) {
                        customer.setNumberOfConsumers(request.getNumberOfConsumers());
                }
                if (request.getGender() != null && !request.getGender().isEmpty()) {
                        customer.setGender(request.getGender());
                }
                if (request.getSpouseName() != null && !request.getSpouseName().isEmpty()) {
                        customer.setSpouseName(request.getSpouseName());
                }
                if (request.getFatherName() != null && !request.getFatherName().isEmpty()) {
                        customer.setFatherName(request.getFatherName());
                }
                if (request.getGrandFatherName() != null && !request.getGrandFatherName().isEmpty()) {
                        customer.setGrandFatherName(request.getGrandFatherName());
                }
                if (request.getDob() != null && !request.getDob().isBlank()) {
                        customer.setDob(request.getDob());
                }

                customer = customerRepository.save(customer);

                MeterReadingCharge initialCharge = new MeterReadingCharge();
                initialCharge.setCustomer(customer);
                initialCharge.setYear(0);
                initialCharge.setMonth(0);
                initialCharge.setReading(
                                customer.getMeterInitialReading() != null
                                                ? customer.getMeterInitialReading().intValue()
                                                : 0);
                initialCharge.setConsumptionUnits(0);
                initialCharge.setUploadDate(LocalDate.now().atStartOfDay());
                initialCharge.setVerifiedDate(LocalDate.now().atStartOfDay());
                initialCharge.setAmount(BigDecimal.ZERO);
                initialCharge.setPaid(true);
                initialCharge.setPaidDate(LocalDate.now().atStartOfDay());

                meterReadingChargeRepository.save(initialCharge);

                return customer;
        }

        /*
         * Search Customers by ID or Name [Normal, Any Status, Full Data] with
         * Pagination
         */
        public Page<SearchResponseCustomerDetailDTO> searchByID(String customerNoQuery, Pageable pageable) {
                if (customerNoQuery == null || customerNoQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                Page<Object[]> results = customerRepository
                                .findCustomersByCustomerNo(customerNoQuery, pageable);

                List<SearchResponseCustomerDetailDTO> dtoList = results.stream()
                                .map(row -> new SearchResponseCustomerDetailDTO(
                                                ((Number) row[0]).longValue(),
                                                (String) row[1],
                                                (String) row[2],
                                                (String) row[3],
                                                (String) row[4],
                                                ((Number) row[5]).longValue(),
                                                (String) row[6],
                                                ((Number) row[7]).longValue(),
                                                (String) row[8],
                                                (Boolean) row[9]))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        public Page<SearchResponseCustomerDetailDTO> searchByName(String customerNameQuery, Pageable pageable) {
                if (customerNameQuery == null || customerNameQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                Page<Object[]> results = customerRepository
                                .findCustomersByCustomerName(customerNameQuery, pageable);

                List<SearchResponseCustomerDetailDTO> dtoList = results.stream()
                                .map(row -> new SearchResponseCustomerDetailDTO(
                                                ((Number) row[0]).longValue(),
                                                (String) row[1],
                                                (String) row[2],
                                                (String) row[3],
                                                (String) row[4],
                                                ((Number) row[5]).longValue(),
                                                (String) row[6],
                                                ((Number) row[7]).longValue(),
                                                (String) row[8],
                                                (Boolean) row[9]))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        public Page<SearchResponseCustomerDetailDTO> searchByIDWithAnyStatus(
                        String customerNoQuery, Pageable pageable) {

                if (customerNoQuery == null || customerNoQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                Page<Object[]> results = customerRepository.findCustomersByCustomerNoWithAnyStatus(
                                customerNoQuery, pageable);

                List<SearchResponseCustomerDetailDTO> dtoList = results.stream()
                                .map(row -> new SearchResponseCustomerDetailDTO(
                                                ((Number) row[0]).longValue(),
                                                (String) row[1],
                                                (String) row[2],
                                                (String) row[3],
                                                (String) row[4],
                                                ((Number) row[5]).longValue(),
                                                (String) row[6],
                                                ((Number) row[7]).longValue(),
                                                (String) row[8],
                                                (Boolean) row[9]))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        public Page<SearchResponseCustomerDetailDTO> searchByNameWithAnyStatus(
                        String customerNameQuery, Pageable pageable) {

                if (customerNameQuery == null || customerNameQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                Page<Object[]> results = customerRepository.findCustomersByCustomerNameWithAnyStatus(
                                customerNameQuery, pageable);

                List<SearchResponseCustomerDetailDTO> dtoList = results.stream()
                                .map(row -> new SearchResponseCustomerDetailDTO(
                                                ((Number) row[0]).longValue(),
                                                (String) row[1],
                                                (String) row[2],
                                                (String) row[3],
                                                (String) row[4],
                                                ((Number) row[5]).longValue(),
                                                (String) row[6],
                                                ((Number) row[7]).longValue(),
                                                (String) row[8],
                                                (Boolean) row[9]))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        public Page<Customer> searchByIDWithFullData(
                        String customerNoQuery, Pageable pageable) {

                if (customerNoQuery == null || customerNoQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                return customerRepository.findCustomerByCustomerNoFullData(
                                customerNoQuery, pageable);
        }

        public Page<Customer> searchByNameFullData(
                        String customerNameQuery, Pageable pageable) {

                if (customerNameQuery == null || customerNameQuery.isEmpty()) {
                        return Page.empty(pageable);
                }

                return customerRepository.findCustomerByCustomerNameFullData(
                                customerNameQuery, pageable);
        }

        public Customer searchByCustomerNumberDirectly(String cno) {
                if (cno != null && !cno.isEmpty()) {
                        Customer result = customerRepository.findByCustomerNo(cno)
                                        .orElseThrow(() -> new RuntimeException("Customer not found"));
                        return result;
                }
                return null;
        }

        public Page<SearchResponseCustomerDetailDTO> getAllCustomers(Pageable pageable) {

                Page<Object[]> results = customerRepository.findAllActiveCustomers(pageable);

                List<SearchResponseCustomerDetailDTO> dtoList = results.stream()
                                .map(row -> new SearchResponseCustomerDetailDTO(
                                                ((Number) row[0]).longValue(),
                                                (String) row[1],
                                                (String) row[2],
                                                (String) row[3],
                                                (String) row[4],
                                                ((Number) row[5]).longValue(),
                                                (String) row[6],
                                                ((Number) row[7]).longValue(),
                                                (String) row[8],
                                                (Boolean) row[9]))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        @Transactional
        public Customer updateCustomer(CustomerRequest request) {
                if (request.getCustomerNumber() == null || request.getCustomerNumber().trim().isEmpty()) {
                        throw new IllegalArgumentException("Customer number is required");
                }

                Customer customer = customerRepository.findByCustomerNo(request.getCustomerNumber())
                                .orElseThrow(() -> new RuntimeException("Customer not found"));

                updateCustomerFields(customer, request);
                return customerRepository.save(customer);
        }

        private void updateCustomerFields(Customer customer, CustomerRequest request) {

                // Customer names - these are already handled correctly with Optional
                Optional.ofNullable(request.getCustomerNameEnglish())
                                .ifPresent(customer::setCustomersNameEnglish);

                Optional.ofNullable(request.getCustomerNameNepali())
                                .ifPresent(customer::setCustomersNameNepali);

                Optional.ofNullable(request.getCitizenshipNumber())
                                .ifPresent(customer::setCitizenshipNo);

                // Citizenship Issue Date - check if not null and not empty before parsing
                if (request.getCitizenshipIssueDate() != null && !request.getCitizenshipIssueDate().isBlank()) {
                        customer.setCitizenshipIssueDate(request.getCitizenshipIssueDate());
                } else {
                        customer.setCitizenshipIssueDate(null);
                }

                Optional.ofNullable(request.getCitizenshipIssueDistrict())
                                .ifPresent(customer::setCitizenshipIssueDistrict);

                Optional.ofNullable(request.getPanNumber())
                                .ifPresent(customer::setPanNumber);

                Optional.ofNullable(request.getAddressEnglish())
                                .ifPresent(customer::setAddressEnglish);

                Optional.ofNullable(request.getAddressNepali())
                                .ifPresent(customer::setAddressNepali);

                Optional.ofNullable(request.getMarga())
                                .ifPresent(customer::setMarga);

                Optional.ofNullable(request.getMobileNumber())
                                .ifPresent(customer::setMobileNumber);

                // Update CustomerType and AmpereRating using IDs directly
                if (request.getCustomerTypeId() != null) {
                        customerTypeRepository.findById(request.getCustomerTypeId())
                                        .ifPresent(customer::setCustomerType);
                }
                if (request.getAmpereRatingId() != null) {
                        ampereRatingRepository.findById(request.getAmpereRatingId())
                                        .ifPresent(customer::setAmpereRating);
                }

                if (request.getTransformerId() != null) {
                        transformerRepository.findById(request.getTransformerId())
                                        .ifPresent(customer::setTransformer);
                }
                if (request.getZoneId() != null) {
                        zoneRepository.findById(request.getZoneId())
                                        .ifPresent(customer::setZone);
                }

                Optional.ofNullable(request.getMeterSerial())
                                .ifPresent(customer::setMeterSerial);

                if (request.getMeterInitialReading() != null && !request.getMeterInitialReading().isEmpty()) {

                        BigDecimal newInitialReading = new BigDecimal(request.getMeterInitialReading());
                        BigDecimal oldInitialReading = customer.getMeterInitialReading();

                        // Only proceed if value is actually changing
                        if (oldInitialReading == null || newInitialReading.compareTo(oldInitialReading) != 0) {

                                boolean hasOtherReadings = meterReadingChargeRepository
                                                .existsByCustomerAndYearGreaterThanAndCancelledFalse(customer, 0);

                                if (hasOtherReadings) {
                                        throw new IllegalStateException(
                                                        "Initial meter reading cannot be modified after meter readings are created");
                                }

                                customer.setMeterInitialReading(newInitialReading);

                                // sync initial MeterReadingCharge
                                MeterReadingCharge initialCharge = meterReadingChargeRepository
                                                .findTopByCustomerAndYearAndMonthAndCancelledFalse(customer, 0, 0)
                                                .orElseThrow(() -> new IllegalStateException(
                                                                "Initial meter reading record not found"));

                                initialCharge.setReading(newInitialReading.intValue());
                                meterReadingChargeRepository.save(initialCharge);
                        }
                }

                Optional.ofNullable(request.getNumberOfConsumers())
                                .ifPresent(customer::setNumberOfConsumers);

                Optional.ofNullable(request.getGender())
                                .ifPresent(customer::setGender);

                Optional.ofNullable(request.getSpouseName())
                                .ifPresent(customer::setSpouseName);

                Optional.ofNullable(request.getFatherName())
                                .ifPresent(customer::setFatherName);

                Optional.ofNullable(request.getGrandFatherName())
                                .ifPresent(customer::setGrandFatherName);

                Optional.ofNullable(request.getNibedanDartaNumber())
                                .ifPresent(customer::setNibedanDartaNumber);

                // Date of Birth - check if not null and not empty before parsing
                if (request.getDob() != null && !request.getDob().isBlank()) {
                        customer.setDob(request.getDob());
                } else {
                        customer.setDob(null);
                }
        }

        public String getCustomerStatus(String customerNo) {
                Customer customer = customerRepository.findByCustomerNoAnyStatus(customerNo)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));
                return customer.isActive() ? "Active" : "Inactive";
        }

        public void UpdateStatus(String customerNo, Boolean status) {
                Customer customer = customerRepository.findByCustomerNoAnyStatus(customerNo)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));
                // check if already activated or deactivated
                if (customer.isActive() == status) {
                        throw new IllegalStateException("Customer " + customerNo + " is already "
                                        + (status ? "active" : "inactive"));
                }
                // update status of customer
                customer.setActive(status);
                customerRepository.save(customer);
        }

        public MeterInfo getMeterInfo(String customerNo) {
                Customer customer = customerRepository.findByCustomerNo(customerNo)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));
                String meterSerial = customer.getMeterSerial();
                MeterReadingCharge lastCharge = meterReadingChargeRepository
                                .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
                int previousReading = lastCharge.getReading();
                String lastReadingUnit = String.valueOf(previousReading);
                return new MeterInfo(meterSerial, lastReadingUnit);
        }

        // find total number of customers
        public Long getTotalCustomers() {
                return customerRepository.count();
        }

        public Page<CustomerFullDetailDTO> getCustomersWithFullDetails(
                        Boolean active,
                        String gender,
                        Long customerTypeId,
                        Long ampereRatingId,
                        Long transformerId,
                        Long zoneId,
                        String cno,
                        String mobile,
                        String sort,
                        String cnoList,
                        String cnameList,
                        String cnoFrom,
                        String cnoTo,
                        Pageable pageable) {

                String[] sortParts = (sort != null && !sort.isBlank()) ? sort.split(",", 2)
                                : new String[] { "customerNo", "asc" };
                String sortField = sortParts[0].trim();
                String sortDir = sortParts.length > 1 ? sortParts[1].trim().toLowerCase() : "asc";

                Page<Object[]> results = customerRepository.findCustomersWithFullDetails(
                                active,
                                (gender != null && gender.isBlank()) ? null : gender,
                                customerTypeId,
                                ampereRatingId,
                                transformerId,
                                zoneId,
                                (cno != null && cno.isBlank()) ? null : cno,
                                (mobile != null && mobile.isBlank()) ? null : mobile,
                                sortField,
                                sortDir,
                                normalizeCnoList(cnoList),
                                (cnameList != null && cnameList.isBlank()) ? null : cnameList,
                                parseCustomerNoToInt(cnoFrom),
                                parseCustomerNoToInt(cnoTo),
                                pageable);

                List<Long> customerIds = results.getContent().stream()
                                .map(row -> ((Number) row[0]).longValue())
                                .toList();

                Map<Long, List<Charge>> unpaidChargesByCustomer = chargeRepository
                                .findByCustomerIdInAndPaidFalseAndCancelledFalse(customerIds)
                                .stream()
                                .collect(Collectors.groupingBy(c -> c.getCustomer().getId()));

                List<CustomerFullDetailDTO> dtoList = results.getContent().stream()
                                .map(row -> mapRowToCustomerFullDetailDTO(row, unpaidChargesByCustomer))
                                .toList();

                return new PageImpl<>(dtoList, pageable, results.getTotalElements());
        }

        private CustomerFullDetailDTO mapRowToCustomerFullDetailDTO(
                        Object[] row,
                        Map<Long, List<Charge>> unpaidChargesByCustomer) {

                CustomerFullDetailDTO dto = new CustomerFullDetailDTO();

                Long customerId = ((Number) row[0]).longValue();
                dto.setId(customerId);
                dto.setCustomerNo((String) row[1]);
                dto.setCustomersNameEnglish((String) row[2]);
                dto.setCustomersNameNepali((String) row[3]);
                dto.setNibedanDartaNumber((String) row[4]);
                dto.setRegistrationDate(row[5] != null ? ((String) row[5]) : null);
                dto.setGender((String) row[6]);
                dto.setSpouseName((String) row[7]);
                dto.setFatherName((String) row[8]);
                dto.setGrandFatherName((String) row[9]);
                dto.setDob(row[10] != null ? ((String) row[10]) : null);
                dto.setCitizenshipNo((String) row[11]);
                dto.setCitizenshipIssueDate(row[12] != null ? ((String) row[12]) : null);
                dto.setCitizenshipIssueDistrict((String) row[13]);
                dto.setAddressEnglish((String) row[14]);
                dto.setAddressNepali((String) row[15]);
                dto.setMarga((String) row[16]);
                dto.setMobileNumber((String) row[17]);
                dto.setNumberOfConsumers((String) row[18]);

                dto.setCustomerType(new CustomerFullDetailDTO.CustomerTypeInfo(
                                ((Number) row[19]).longValue(),
                                (String) row[20]));

                dto.setAmpereRating(new CustomerFullDetailDTO.AmpereRatingInfo(
                                ((Number) row[21]).longValue(),
                                (String) row[22]));

                if (row[23] != null) {
                        dto.setTransformer(new CustomerFullDetailDTO.TransformerInfo(
                                        ((Number) row[23]).longValue(),
                                        (String) row[24]));
                }

                if (row[25] != null) {
                        dto.setZone(new CustomerFullDetailDTO.ZoneInfo(
                                        ((Number) row[25]).longValue(),
                                        (String) row[26]));
                }

                dto.setMeterSerial((String) row[27]);
                dto.setActive((Boolean) row[29]);

                dto.setCurrentReading(row[31] != null ? new BigDecimal(row[31].toString()) : BigDecimal.ZERO);
                dto.setPanNumber((String) row[32]);

                BigDecimal ledgerBalance = row[30] != null ? new BigDecimal(row[30].toString()) : BigDecimal.ZERO;
                BigDecimal penalty = calculatePenaltyForCustomer(customerId, unpaidChargesByCustomer);
                dto.setTotalDue(ledgerBalance.add(penalty).setScale(0, RoundingMode.HALF_UP));

                return dto;
        }

        private Integer parseCustomerNoToInt(String cno) {
                if (cno == null || cno.isBlank())
                        return null;
                String numPart = cno.startsWith("C-") ? cno.substring(2) : cno;
                try {
                        return Integer.parseInt(numPart);
                } catch (NumberFormatException e) {
                        return null;
                }
        }

        // Accepts "1,19" or "C-0001,C-0019" or any mix; returns "C-0001,C-0019"
        private String normalizeCnoList(String cnoList) {
                if (cnoList == null || cnoList.isBlank())
                        return null;
                return java.util.Arrays.stream(cnoList.split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .map(s -> {
                                        if (s.startsWith("C-"))
                                                return s;
                                        try {
                                                return String.format("C-%04d", Integer.parseInt(s));
                                        } catch (NumberFormatException e) {
                                                return s;
                                        }
                                })
                                .collect(Collectors.joining(","));
        }

        private BigDecimal calculatePenaltyForCustomer(
                        Long customerId,
                        Map<Long, List<Charge>> unpaidChargesByCustomer) {

                List<Charge> charges = unpaidChargesByCustomer.getOrDefault(customerId, List.of());
                BigDecimal penalty = BigDecimal.ZERO;
                for (Charge charge : charges) {
                        if (charge.isPenaltyApplicable()) {
                                BigDecimal p = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);
                                if (p.compareTo(BigDecimal.ZERO) > 0) {
                                        penalty = penalty.add(p);
                                }
                        }
                }
                return penalty;
        }

}
