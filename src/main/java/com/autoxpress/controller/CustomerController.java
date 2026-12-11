
package com.autoxpress.controller;

import com.autoxpress.model.Customer;
import com.autoxpress.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.dao.DataAccessException;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addCustomer(@RequestBody Customer customer, Authentication authentication) {

        if (customer.getCustomerName() == null ||
                customer.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name is required.");
        }

        if (customer.getCustomerType() == null ||
                !(customer.getCustomerType().equals("Individual") ||
                        customer.getCustomerType().equals("Organization"))) {
            throw new IllegalArgumentException(
                    "Customer type must be Individual or Organization.");
        }

        customerRepository.save(customer, authentication.getName());

        return "Customer registered successfully!";
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<String> updateCustomer(
            @PathVariable int customerId, @RequestBody Customer customer,
            Authentication authentication) {
        customer.setCustomerId(customerId);
        validateCustomer(customer);
        return customerRepository.update(customer, authentication.getName()) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Customer updated successfully.");
    }

    @PatchMapping("/{customerId}/archive")
    public ResponseEntity<String> archiveCustomer(@PathVariable int customerId) {
        return customerRepository.archiveById(customerId) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Customer archived successfully.");
    }

    private void validateCustomer(Customer customer) {
        if (customer.getCustomerName() == null || customer.getCustomerName().trim().isEmpty())
            throw new IllegalArgumentException("Customer name is required.");
        if (!("Individual".equals(customer.getCustomerType()) || "Organization".equals(customer.getCustomerType())))
            throw new IllegalArgumentException("Customer type must be Individual or Organization.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidCustomer(
            IllegalArgumentException exception) {
        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> handleDatabaseError(DataAccessException exception) {
        Throwable cause = exception.getMostSpecificCause();
        String message = cause == null ? exception.getMessage() : cause.getMessage();
        return ResponseEntity.internalServerError()
                .body("Customer database error: " + message);
    }
}
