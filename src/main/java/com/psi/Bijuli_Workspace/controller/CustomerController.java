package com.psi.Bijuli_Workspace.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.psi.Bijuli_Workspace.dto.MessageResponse;
import com.psi.Bijuli_Workspace.dto.CustomerRequest;
import com.psi.Bijuli_Workspace.dto.SearchResponse;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.service.CustomerService;

@RestController
@RequestMapping("/api")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<Customer> registerCustomer(@RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.registerCustomer(request));
    }

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> searchCustomers(
            @RequestParam(required = false) String cno,
            @RequestParam(required = false) String cname) {
        try {
            List<Customer> customers = customerService.searchCustomers(cno, cname);
            
            if (customers.isEmpty()) {
                logger.info("No customers found for search criteria: cno={}, cname={}", cno, cname);
                return ResponseEntity.ok(new SearchResponse("No customers found matching the search criteria", null));
            }
            
            logger.info("Found {} customers for search criteria: cno={}, cname={}", customers.size(), cno, cname);
            return ResponseEntity.ok(new SearchResponse(null, customers));
        } catch (Exception e) {
            logger.error("Error during customer search: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new SearchResponse("Error during customer search: " + e.getMessage(), null));
        }
    }

    @PatchMapping("/edit")
    public ResponseEntity<Customer> editCustomer(@RequestBody CustomerRequest request) {
        try {
            Customer updatedCustomer = customerService.updateCustomer(request);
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

    @PatchMapping("/deactivate/{customerNo}")
    public ResponseEntity<MessageResponse> deactivateCustomer(@PathVariable String customerNo) {
        try {
            customerService.deactivateCustomer(customerNo);
            logger.info("Customer deactivated successfully: {}", customerNo);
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

    @PatchMapping("/reactivate/{customerNo}")
    public ResponseEntity<MessageResponse> reactivateCustomer(@PathVariable String customerNo) {
        try {
            customerService.reactivateCustomer(customerNo);
            logger.info("Customer reactivated successfully: {}", customerNo);
            return ResponseEntity.ok(new MessageResponse("Customer reactivated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Customer not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Customer not found"));
            }
            logger.error("Error reactivating customer: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error reactivating customer: " + e.getMessage()));
        }
    }
}