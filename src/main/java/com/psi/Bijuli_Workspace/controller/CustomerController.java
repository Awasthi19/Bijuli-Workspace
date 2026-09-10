package com.psi.Bijuli_Workspace.controller;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.CustomerFullDetailDTO;
import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.dto.MessageResponse;
import com.psi.Bijuli_Workspace.dto.MeterInfo;
import com.psi.Bijuli_Workspace.dto.MeterInfoDTO;
import com.psi.Bijuli_Workspace.dto.SearchResponseCustomerDetailDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.service.ChargeCreationService;
import com.psi.Bijuli_Workspace.service.CustomerService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ChargeCreationService chargeCreationService;

    @PostMapping("/register")
    public ResponseEntity<Customer> registerCustomer(@RequestBody CustomerRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Customer x = customerService.registerCustomer(request);

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                x.getId(),
                "Customer registered: ",
                "");
        return ResponseEntity.ok(x);
    }

    @GetMapping("/search/")
    public ResponseEntity<Customer> getCustomerSearchResult(
            @RequestParam(required = false) String cno) {
        try {
            Customer customers = customerService.searchByCustomerNumberDirectly(cno);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/customers")
    public ResponseEntity<Page<CustomerFullDetailDTO>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Long customerTypeId,
            @RequestParam(required = false) Long ampereRatingId,
            @RequestParam(required = false) Long transformerId,
            @RequestParam(required = false) Long zoneId,
            @RequestParam(required = false) String cno,
            @RequestParam(required = false) String mobile,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String cnoList,
            @RequestParam(required = false) String cnameList,
            @RequestParam(required = false) String cnoFrom,
            @RequestParam(required = false) String cnoTo) {

        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerFullDetailDTO> customers = customerService.getCustomersWithFullDetails(
                active, gender, customerTypeId, ampereRatingId, transformerId, zoneId, cno, mobile, sort,
                cnoList, cnameList, cnoFrom, cnoTo, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/by-number")
    public ResponseEntity<Page<SearchResponseCustomerDetailDTO>> searchCustomersByNumber(
            @RequestParam(required = false) String cno,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<SearchResponseCustomerDetailDTO> customers = customerService.searchByID(cno, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/by-name")
    public ResponseEntity<Page<SearchResponseCustomerDetailDTO>> searchCustomersByName(
            @RequestParam(required = false) String cname,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<SearchResponseCustomerDetailDTO> customers = customerService.searchByName(cname, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/any/by-number")
    public ResponseEntity<Page<SearchResponseCustomerDetailDTO>> searchCustomersByNumberWithAnyStatus(
            @RequestParam(required = false) String cno,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<SearchResponseCustomerDetailDTO> customers = customerService.searchByIDWithAnyStatus(cno, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/any/by-name")
    public ResponseEntity<Page<SearchResponseCustomerDetailDTO>> searchCustomersByNameWithAnyStatus(
            @RequestParam(required = false) String cname,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<SearchResponseCustomerDetailDTO> customers = customerService.searchByNameWithAnyStatus(cname, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/full-data/by-number")
    public ResponseEntity<Page<Customer>> searchCustomersByNumberFullData(
            @RequestParam(required = false) String cno,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> customers = customerService.searchByIDWithFullData(cno, pageable);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search/full-data/by-name")
    public ResponseEntity<Page<Customer>> searchCustomersByNameFullData(
            @RequestParam(required = false) String cname,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> customers = customerService.searchByNameFullData(cname, pageable);

        return ResponseEntity.ok(customers);
    }

    @PatchMapping("/edit")
    public ResponseEntity<Customer> editCustomer(@RequestBody CustomerRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            Customer updatedCustomer = customerService.updateCustomer(request);

            String username = authentication.getName();
            ActivityLogger.log(
                    username,
                    updatedCustomer.getId(),
                    "Customer updated: " + updatedCustomer.getCustomerNo(),
                    "");
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Customer not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(null); // Or return an error message
            }
            logger.error("Error updating customer: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    // get status of customer
    @GetMapping("/status/{customerNo}")
    public ResponseEntity<String> getCustomerStatus(@PathVariable String customerNo) {
        try {
            String status = customerService.getCustomerStatus(customerNo);
            return ResponseEntity.ok(status);
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Customer not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Customer not found");
            }
            logger.error("Error retrieving customer status: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving customer status: " + e.getMessage());
        }
    }

    @PatchMapping("/update-status/{customerNo}/{status}")
    public ResponseEntity<MessageResponse> deactivateCustomer(@PathVariable String customerNo,
            @PathVariable Boolean status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        try {
            customerService.UpdateStatus(customerNo, status);
            logger.info("Customer deactivated successfully: {}", customerNo);

            ActivityLogger.log(
                    username,
                    null,
                    "Customer deactivated successfully: " + customerNo,
                    "");
            return ResponseEntity.ok(new MessageResponse("Customer deactivated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Customer not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Customer not found"));
            }
            logger.error("Error deactivating customer: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error deactivating customer: " + e.getMessage()));
        }
    }

    @GetMapping("/meter-info")
    public ResponseEntity<MeterInfo> getMeterInfo(@RequestParam String customerNo) {
        try {

            MeterInfo meterInfo = customerService.getMeterInfo(customerNo);
            return ResponseEntity.ok(meterInfo);
        } catch (RuntimeException e) {
            logger.error("Error retrieving meter info: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PostMapping("/update-meter-info")
    public ResponseEntity<String> updateMeterInfo(@RequestBody MeterInfoDTO meterInfoDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        try {
            String updatedMeterInfo = chargeCreationService.updateMeterInfo(meterInfoDTO);

            ActivityLogger.log(
                    username,
                    null,
                    "Meter info updated successfully: " + meterInfoDTO.getCustomerNumber(),
                    "New Meter Serial: " + meterInfoDTO.getNewMeterSerial());
            return ResponseEntity.ok(updatedMeterInfo);
        } catch (RuntimeException e) {
            logger.error("Error updating meter info for DTO: {}", meterInfoDTO, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update meter info: " + e.getMessage());
        }
    }

    @GetMapping("/customer-total")
    public ResponseEntity<Long> getTotalCustomers() {
        try {
            Long totalCustomers = customerService.getTotalCustomers();
            return ResponseEntity.ok(totalCustomers);
        } catch (RuntimeException e) {
            logger.error("Error retrieving total customers: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

}
