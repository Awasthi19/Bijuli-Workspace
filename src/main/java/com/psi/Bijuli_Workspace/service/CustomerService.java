package com.psi.Bijuli_Workspace.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerTypeRepository customerTypeRepository;
    
    @Autowired
    private NumberGenerator numberGenerator;

    public Customer registerCustomer(CustomerRequest request) {
        Customer customer = new Customer();

        // Always generate customer number and Nibedan Darta number
        String customerNumber = numberGenerator.generateCustomerNumber();
        String nibedanDartaNumber = numberGenerator.generateNibedanDartaNumber();
        
        customer.setCustomerNo(customerNumber);
        customer.setNibedanDartaNumber(nibedanDartaNumber);
        
        customer.setRegistrationDate(request.getRegistrationDate() != null ? 
            LocalDate.parse(request.getRegistrationDate()) : null);
        customer.setCustomersNameEnglish(request.getCustomerNameEnglish());
        customer.setCustomersNameNepali(request.getCustomerNameNepali());
        customer.setCitizenshipNo(request.getCitizenshipNumber());
        customer.setCitizenshipIssueDate(request.getCitizenshipIssueDate() != null ? 
            LocalDate.parse(request.getCitizenshipIssueDate()) : null);
        customer.setCitizenshipIssueDistrict(request.getCitizenshipIssueDistrict());
        customer.setAddressEnglish(request.getAddressEnglish());
        customer.setAddressNepali(request.getAddressNepali());
        customer.setMarga(request.getMarga());
        customer.setMobileNumber(request.getMobileNumber());
        
        // Look up and set the CustomerType
        if (request.getCustomerTypeName() != null && request.getAmpereRating() != null) {
            customerTypeRepository.findByCustomerTypeNameAndAmpereRating(
                request.getCustomerTypeName(), 
                request.getAmpereRating()
            ).ifPresent(customer::setCustomerType);
        }
        
        customer.setMeterSerial(request.getMeterSerial());
        customer.setMeterInitialReading(request.getMeterInitialReading());
        
        customer.setNumberOfConsumers(request.getNumberOfConsumers());
        customer.setGender(request.getGender());
        customer.setSpouseName(request.getSpouseName());
        customer.setFatherName(request.getFatherName());
        customer.setGrandFatherName(request.getGrandFatherName());
        customer.setDob(request.getDob() != null ? 
            LocalDate.parse(request.getDob()) : null);

        customer = customerRepository.save(customer);
        return customer;
    }

    public List<Customer> searchCustomers(String customerIdQuery, String customerNameQuery) {
        if (customerIdQuery != null && !customerIdQuery.isEmpty() && 
            customerNameQuery != null && !customerNameQuery.isEmpty()) {
            
            List<Customer> idResults = new ArrayList<>();
            try {
                customerRepository.findById(Long.valueOf(customerIdQuery)).ifPresent(idResults::add);
            } catch (NumberFormatException e) {
                idResults = customerRepository.findByCustomerNoContainingIgnoreCase(customerIdQuery);
            }
            
            List<Customer> nameResults = customerRepository.findByCustomersNameContainingIgnoreCase(customerNameQuery);
            return idResults.stream()
                    .filter(nameResults::contains)
                    .collect(Collectors.toList());
        }
        else if (customerIdQuery != null && !customerIdQuery.isEmpty()) {
            try {
                Optional<Customer> byId = customerRepository.findById(Long.valueOf(customerIdQuery));
                if (byId.isPresent()) {
                    return List.of(byId.get());
                }
            } catch (NumberFormatException e) {
                // Not a numeric ID
            }
            
            Optional<Customer> exactMatch = customerRepository.findByCustomerNo(customerIdQuery);
            if (exactMatch.isPresent()) {
                return List.of(exactMatch.get());
            }
            
            return customerRepository.findByCustomerNoContainingIgnoreCase(customerIdQuery);
        } 
        else if (customerNameQuery != null && !customerNameQuery.isEmpty()) {
            return customerRepository.findByCustomersNameContainingIgnoreCase(customerNameQuery);
        } 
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
                .map(LocalDate::parse)
                .ifPresent(customer::setRegistrationDate);
                
        Optional.ofNullable(request.getCustomerNameEnglish())
                .ifPresent(customer::setCustomersNameEnglish);
                
        Optional.ofNullable(request.getCustomerNameNepali())
                .ifPresent(customer::setCustomersNameNepali);
                
        Optional.ofNullable(request.getCitizenshipNumber())
                .ifPresent(customer::setCitizenshipNo);
                
        Optional.ofNullable(request.getCitizenshipIssueDate())
                .map(LocalDate::parse)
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
        
        // Update customer type based on whether one or both components changed
        if (request.getCustomerTypeName() != null || request.getAmpereRating() != null) {
            // Get the current values if new ones aren't provided
            String typeName = request.getCustomerTypeName() != null ? 
                request.getCustomerTypeName() : 
                (customer.getCustomerType() != null ? customer.getCustomerType().getCustomerTypeName() : null);
                
            String ampereRating = request.getAmpereRating() != null ? 
                request.getAmpereRating() : 
                (customer.getCustomerType() != null ? customer.getCustomerType().getAmpereRating() : null);
            
            // Only attempt to find and update customer type if we have both values
            if (typeName != null && ampereRating != null) {
                customerTypeRepository.findByCustomerTypeNameAndAmpereRating(typeName, ampereRating)
                    .ifPresent(customer::setCustomerType);
            }
        }
                
        Optional.ofNullable(request.getMeterSerial())
                .ifPresent(customer::setMeterSerial);
                
        Optional.ofNullable(request.getMeterInitialReading())
                .ifPresent(customer::setMeterInitialReading);
                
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
                .map(LocalDate::parse)
                .ifPresent(customer::setDob);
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