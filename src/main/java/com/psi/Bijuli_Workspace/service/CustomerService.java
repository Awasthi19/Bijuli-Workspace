package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.dto.MeterInfo;
import com.psi.Bijuli_Workspace.dto.SearchResponseCustomerDetailDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;

@Service
public class CustomerService {

        @Autowired
        private CustomerRepository customerRepository;

        @Autowired
        private CustomerTypeRepository customerTypeRepository;

        @Autowired
        private AmpereRatingRepository ampereRatingRepository;

        @Autowired
        private NumberGenerator numberGenerator;

        @Autowired
        private MeterReadingChargeRepository meterReadingChargeRepository;

        public Customer registerCustomer(CustomerRequest request) {
                Customer customer = new Customer();

                // Always generate customer number and Nibedan Darta number
                String customerNumber = numberGenerator.generateCustomerNumber();
                String nibedanDartaNumber = numberGenerator.generateNibedanDartaNumber();

                customer.setCustomerNo(customerNumber);
                customer.setNibedanDartaNumber(nibedanDartaNumber);

                // Required fields
                customer.setRegistrationDate(
                                request.getRegistrationDate() != null ? LocalDate.parse(request.getRegistrationDate())
                                                : null);
                customer.setCustomersNameEnglish(request.getCustomerNameEnglish());
                customer.setCustomersNameNepali(request.getCustomerNameNepali());
                customer.setMeterSerial(request.getMeterSerial());
                BigDecimal meterInitialReading = request.getMeterInitialReading() != null
                                && !request.getMeterInitialReading().isEmpty()
                                                ? new BigDecimal(request.getMeterInitialReading())
                                                : BigDecimal.ZERO; // Default to 0 if not provided
                customer.setMeterInitialReading(meterInitialReading);

                // Set CustomerType and AmpereRating using IDs directly
                if (request.getCustomerTypeId() != null) {
                        customerTypeRepository.findById(request.getCustomerTypeId())
                                        .ifPresent(customer::setCustomerType);
                }
                if (request.getAmpereRatingId() != null) {
                        ampereRatingRepository.findById(request.getAmpereRatingId())
                                        .ifPresent(customer::setAmpereRating);
                }

                // Optional fields: only set if provided
                if (request.getCitizenshipNumber() != null && !request.getCitizenshipNumber().isEmpty()) {
                        customer.setCitizenshipNo(request.getCitizenshipNumber());
                }
                if (request.getCitizenshipIssueDate() != null && !request.getCitizenshipIssueDate().isEmpty()) {
                        customer.setCitizenshipIssueDate(LocalDate.parse(request.getCitizenshipIssueDate()));
                }
                if (request.getCitizenshipIssueDistrict() != null && !request.getCitizenshipIssueDistrict().isEmpty()) {
                        customer.setCitizenshipIssueDistrict(request.getCitizenshipIssueDistrict());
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
                if (request.getDob() != null && !request.getDob().isEmpty()) {
                        customer.setDob(LocalDate.parse(request.getDob()));
                }

                customer = customerRepository.save(customer);

                MeterReadingCharge initialCharge = new MeterReadingCharge();
                initialCharge.setCustomer(customer);
                initialCharge.setYear(0);
                initialCharge.setMonth(0);
                initialCharge.setReading(0);
                initialCharge.setConsumptionUnits(0);
                initialCharge.setUploadDate(LocalDate.now().atStartOfDay());
                initialCharge.setVerifiedDate(LocalDate.now().atStartOfDay());
                initialCharge.setAmount(BigDecimal.ZERO);
                initialCharge.setPaid(true);
                initialCharge.setPaidDate(LocalDate.now().atStartOfDay());

                meterReadingChargeRepository.save(initialCharge);

                return customer;
        }

        public Customer searchByCustomerNumberDirectly(String cno) {
                if (cno != null && !cno.isEmpty()) {
                        Customer result = customerRepository.findByCustomerNo(cno)
                                        .orElseThrow(() -> new RuntimeException("Customer not found"));
                        return result;
                }
                return null;
        }

        public List<SearchResponseCustomerDetailDTO> searchByID(String customerNoQuery) {
                if (customerNoQuery != null && !customerNoQuery.isEmpty()) {
                        List<Object[]> results = customerRepository.findCustomersByCustomerNo(customerNoQuery);
                        return results.stream()
                                        .map(row -> new SearchResponseCustomerDetailDTO(
                                                        ((Number) row[0]).longValue(),
                                                        (String) row[1],
                                                        (String) row[2],
                                                        (String) row[3],
                                                        (String) row[4],
                                                        ((Number) row[5]).longValue(),
                                                        (String) row[6],
                                                        ((Number) row[7]).longValue(),
                                                        (String) row[8]))
                                        .collect(Collectors.toList());
                }
                return Collections.emptyList();
        }

        public List<SearchResponseCustomerDetailDTO> searchByName(String customerNameQuery) {
                if (customerNameQuery != null && !customerNameQuery.isEmpty()) {
                        List<Object[]> results = customerRepository.findCustomersByCustomerName(customerNameQuery);
                        return results.stream()
                                        .map(row -> new SearchResponseCustomerDetailDTO(
                                                        ((Number) row[0]).longValue(),
                                                        (String) row[1],
                                                        (String) row[2],
                                                        (String) row[3],
                                                        (String) row[4],
                                                        ((Number) row[5]).longValue(),
                                                        (String) row[6],
                                                        ((Number) row[7]).longValue(),
                                                        (String) row[8]))
                                        .collect(Collectors.toList());
                }
                return Collections.emptyList();
        }

        public List<SearchResponseCustomerDetailDTO> searchByIDWithAnyStatus(String customerNoQuery) {
                if (customerNoQuery != null && !customerNoQuery.isEmpty()) {
                        List<Object[]> results = customerRepository
                                        .findCustomersByCustomerNoWithAnyStatus(customerNoQuery);
                        return results.stream()
                                        .map(row -> new SearchResponseCustomerDetailDTO(
                                                        ((Number) row[0]).longValue(),
                                                        (String) row[1],
                                                        (String) row[2],
                                                        (String) row[3],
                                                        (String) row[4],
                                                        ((Number) row[5]).longValue(),
                                                        (String) row[6],
                                                        ((Number) row[7]).longValue(),
                                                        (String) row[8]))
                                        .collect(Collectors.toList());
                }
                return Collections.emptyList();
        }

        public List<SearchResponseCustomerDetailDTO> searchByNameWithAnyStatus(String customerNameQuery) {
                if (customerNameQuery != null && !customerNameQuery.isEmpty()) {
                        List<Object[]> results = customerRepository
                                        .findCustomersByCustomerNameWithAnyStatus(customerNameQuery);
                        return results.stream()
                                        .map(row -> new SearchResponseCustomerDetailDTO(
                                                        ((Number) row[0]).longValue(),
                                                        (String) row[1],
                                                        (String) row[2],
                                                        (String) row[3],
                                                        (String) row[4],
                                                        ((Number) row[5]).longValue(),
                                                        (String) row[6],
                                                        ((Number) row[7]).longValue(),
                                                        (String) row[8]))
                                        .collect(Collectors.toList());
                }
                return Collections.emptyList();
        }

        public List<Customer> searchByIDWithFullData(String customerNoQuery) {
                if (customerNoQuery != null && !customerNoQuery.isEmpty()) {
                        List<Customer> results = customerRepository.findCustomerByCustomerNoFullData(customerNoQuery);
                        return results;
                }
                return Collections.emptyList();
        }

        public List<Customer> searchByNameFullData(String customerNameQuery) {
                if (customerNameQuery != null && !customerNameQuery.isEmpty()) {
                        List<Customer> results = customerRepository
                                        .findCustomerByCustomerNameFullData(customerNameQuery);
                        return results;
                }
                return Collections.emptyList();
        }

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
                if (request.getCitizenshipIssueDate() != null && !request.getCitizenshipIssueDate().isEmpty()) {
                        customer.setCitizenshipIssueDate(LocalDate.parse(request.getCitizenshipIssueDate()));
                }

                Optional.ofNullable(request.getCitizenshipIssueDistrict())
                                .ifPresent(customer::setCitizenshipIssueDistrict);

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

                Optional.ofNullable(request.getMeterSerial())
                                .ifPresent(customer::setMeterSerial);

                // Meter Initial Reading - check if not null and not empty before parsing
                if (request.getMeterInitialReading() != null && !request.getMeterInitialReading().isEmpty()) {
                        customer.setMeterInitialReading(new BigDecimal(request.getMeterInitialReading()));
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
                if (request.getDob() != null && !request.getDob().isEmpty()) {
                        customer.setDob(LocalDate.parse(request.getDob()));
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

}