package com.psi.Bijuli_Workspace.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.config.DateConverter;
import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DateConverter dateConverter;

    public Customer registerCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setCustomerNo(request.getCustomerNumber());
        customer.setRegistrationDate(request.getRegistrationDate() != null ? dateConverter.bsToAd(request.getRegistrationDate()) : null);
        customer.setMeterConnectedDate(request.getMeterConnectedDate() != null ? dateConverter.bsToAd(request.getMeterConnectedDate()) : null);
        customer.setCustomersNameEnglish(request.getCustomerNameEnglish());
        customer.setCustomersNameNepali(request.getCustomerNameNepali());
        customer.setCitizenshipNo(request.getCitizenshipNumber());
        customer.setCitizenshipIssueDate(request.getCitizenshipIssueDate() != null ? dateConverter.bsToAd(request.getCitizenshipIssueDate()) : null);
        customer.setCitizenshipIssueDistrict(request.getCitizenshipIssueDistrict());
        customer.setAddressEnglish(request.getAddressEnglish());
        customer.setAddressNepali(request.getAddressNepali());
        customer.setMarga(request.getMarga());
        customer.setMobileNumber(request.getMobileNumber());
        customer.setMeterStatus(request.getMeterStatus());
        customer.setCustomerType(request.getCustomerType());
        customer.setAmpereRating(request.getAmpereRating());
        customer.setMeterSerial(request.getMeterSerial());
        customer.setMeterInitialReading(request.getMeterInitialReading());
        customer.setReadingEffectiveDate(request.getReadingEffectiveDate() != null ? dateConverter.bsToAd(request.getReadingEffectiveDate()) : null);
        customer.setNumberOfConsumers(request.getNumberOfConsumers());
        customer.setGender(request.getGender());
        customer.setSpouseName(request.getSpouseName());
        customer.setFatherName(request.getFatherName());
        customer.setGrandFatherName(request.getGrandFatherName());
        customer.setNibedanDartaNumber(request.getNibedanDartaNumber());
        customer.setDob(request.getDob() != null ? dateConverter.bsToAd(request.getDob()) : null);
        customer.setTransformer(request.getTransformer());

        customer = customerRepository.save(customer);

        return customer;
    }

    public List<Customer> searchCustomers(String customerIdQuery, String customerNameQuery) {
        // If both queries are provided, search by both criteria
        if (customerIdQuery != null && !customerIdQuery.isEmpty() && 
            customerNameQuery != null && !customerNameQuery.isEmpty()) {
            
            List<Customer> idResults = new ArrayList<>();
            try {
                // Try to find by numeric ID
                Long id = Long.parseLong(customerIdQuery);
                customerRepository.findById(id).ifPresent(idResults::add);
            } catch (NumberFormatException e) {
                // If not a number, try to find by partial customerNo match
                idResults = customerRepository.findByCustomerNoContainingIgnoreCase(customerIdQuery);
            }
            
            // Find by name
            List<Customer> nameResults = customerRepository.findByCustomersNameContainingIgnoreCase(customerNameQuery);
            
            // Combine results (keeping only customers that match both criteria)
            return idResults.stream()
                    .filter(nameResults::contains)
                    .collect(Collectors.toList());
        }
        // If only ID query is provided
        else if (customerIdQuery != null && !customerIdQuery.isEmpty()) {
            try {
                // Try to find by numeric ID first
                Long id = Long.parseLong(customerIdQuery);
                Optional<Customer> byId = customerRepository.findById(id);
                if (byId.isPresent()) {
                    return List.of(byId.get());
                }
            } catch (NumberFormatException e) {
                // Not a numeric ID, continue to next check
            }
            
            // Try exact match on customerNo
            Optional<Customer> exactMatch = customerRepository.findByCustomerNo(customerIdQuery);
            if (exactMatch.isPresent()) {
                return List.of(exactMatch.get());
            }
            
            // If no exact match, try partial match
            return customerRepository.findByCustomerNoContainingIgnoreCase(customerIdQuery);
        } 
        // If only name query is provided
        else if (customerNameQuery != null && !customerNameQuery.isEmpty()) {
            // Search by name
            return customerRepository.findByCustomersNameContainingIgnoreCase(customerNameQuery);
        } 
        // If no query parameters, return all customers
        else {
            return customerRepository.findAll();
        }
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
        Optional.ofNullable(request.getRegistrationDate())
                .map(dateConverter::bsToAd)
                .ifPresent(customer::setRegistrationDate);
                
        Optional.ofNullable(request.getMeterConnectedDate())
                .map(dateConverter::bsToAd)
                .ifPresent(customer::setMeterConnectedDate);
                
        Optional.ofNullable(request.getCustomerNameEnglish())
                .ifPresent(customer::setCustomersNameEnglish);
                
        Optional.ofNullable(request.getCustomerNameNepali())
                .ifPresent(customer::setCustomersNameNepali);
                
        Optional.ofNullable(request.getCitizenshipNumber())
                .ifPresent(customer::setCitizenshipNo);
                
        Optional.ofNullable(request.getCitizenshipIssueDate())
                .map(dateConverter::bsToAd)
                .ifPresent(customer::setCitizenshipIssueDate);
                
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
                
        Optional.ofNullable(request.getMeterStatus())
                .ifPresent(customer::setMeterStatus);
                
        Optional.ofNullable(request.getCustomerType())
                .ifPresent(customer::setCustomerType);
                
        Optional.ofNullable(request.getAmpereRating())
                .ifPresent(customer::setAmpereRating);
                
        Optional.ofNullable(request.getMeterSerial())
                .ifPresent(customer::setMeterSerial);
                
        Optional.ofNullable(request.getMeterInitialReading())
                .ifPresent(customer::setMeterInitialReading);
                
        Optional.ofNullable(request.getReadingEffectiveDate())
                .map(dateConverter::bsToAd)
                .ifPresent(customer::setReadingEffectiveDate);
                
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
                
        Optional.ofNullable(request.getDob())
                .map(dateConverter::bsToAd)
                .ifPresent(customer::setDob);
                
        Optional.ofNullable(request.getTransformer())
                .ifPresent(customer::setTransformer);
    }
    
    public void deactivateCustomer(String customerNo) {
        Customer customer = customerRepository.findByCustomerNoAnyStatus(customerNo)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        if (!customer.isActive()) {
            throw new IllegalStateException("Customer " + customerNo + " is already inactive");
        }
        
        customer.setActive(false);
        customerRepository.save(customer);
    }
    
    public void reactivateCustomer(String customerNo) {
        Customer customer = customerRepository.findByCustomerNoAnyStatus(customerNo)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        if (customer.isActive()) {
            throw new IllegalStateException("Customer " + customerNo + " is already active");
        }
        
        customer.setActive(true);
        customerRepository.save(customer);
    }

    
}