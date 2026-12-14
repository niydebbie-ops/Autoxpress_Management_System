
package com.autoxpress.controller;

import com.autoxpress.model.ClinicService;
import com.autoxpress.repository.ClinicServiceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataAccessException;

@RestController
@RequestMapping("/api/clinic-services")
public class ClinicServiceController {

    private final ClinicServiceRepository clinicServiceRepository;

    public ClinicServiceController(
            ClinicServiceRepository clinicServiceRepository) {
        this.clinicServiceRepository = clinicServiceRepository;
    }

    @GetMapping
    public List<ClinicService> getAllServices() {
        return clinicServiceRepository.findAll();
    }

    @PatchMapping("/{serviceId}/archive")
    public ResponseEntity<String> archiveService(@PathVariable int serviceId) {
        return clinicServiceRepository.archiveById(serviceId) == 0 ? ResponseEntity.notFound().build() : ResponseEntity.ok("Clinic service archived successfully.");
    }

    @PostMapping
    public void createService(@RequestBody ClinicServiceRequest request, Authentication authentication) {
        ClinicService service = request.toService();
        if (service.getServiceDate() == null) service.setServiceDate(LocalDateTime.now());
        calculateClinicBalance(service);
        if (service.getServiceCharge() == null || service.getServiceCharge().signum() < 0
                || service.getAmountPaid() == null || service.getAmountPaid().signum() < 0
                || service.getAmountPaid().compareTo(service.getServiceCharge()) > 0
                || service.getServiceChargeDue() == null || service.getServiceChargeDue().signum() < 0
                || service.getCustomerId() <= 0 || service.getVehicleRegistration() == null
                || service.getVehicleRegistration().isBlank() || service.getTireDescription() == null
                || service.getTireDescription().isBlank() || service.getServiceDescription() == null
                || service.getServiceDescription().isBlank() || service.getServiceStatus() == null
                || service.getServiceStatus().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clinic service could not be recorded.");
        }
        try {
            if (clinicServiceRepository.save(service, authentication.getName()) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clinic service could not be recorded.");
            }
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Clinic service could not be saved. Check that the customer exists and clinic table is configured.", exception);
        }
    }

    @PutMapping("/{serviceId}")
    public void updateService(@PathVariable int serviceId, @RequestBody ClinicServiceRequest request) {
        ClinicService service = request.toService();
        if (service.getServiceDate() == null) service.setServiceDate(LocalDateTime.now());
        calculateClinicBalance(service);
        if (service.getServiceCharge() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service charge is required.");
        if (service.getServiceCharge().signum() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service charge cannot be negative.");
        if (service.getAmountPaid() == null || service.getAmountPaid().signum() < 0
                || service.getAmountPaid().compareTo(service.getServiceCharge()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount paid must be between zero and the service charge.");
        }
        if (service.getServiceChargeDue() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service charge due is required.");
        if (service.getServiceChargeDue().signum() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service charge due cannot be negative.");
        if (service.getCustomerId() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid customer is required.");
        if (service.getServiceDescription() == null || service.getServiceDescription().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service description is required.");
        if (service.getServiceStatus() == null || service.getServiceStatus().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service status is required.");
        try {
            if (!clinicServiceRepository.update(serviceId, service)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic service was not found.");
            }
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Clinic service could not be updated: " + exception.getMostSpecificCause().getMessage(), exception);
        }
    }

    private void calculateClinicBalance(ClinicService service) {
        if (service.getAmountPaid() == null) service.setAmountPaid(BigDecimal.ZERO);
        if (service.getServiceChargeDue() == null && service.getServiceCharge() != null) {
            service.setServiceChargeDue(service.getServiceCharge().subtract(service.getAmountPaid()));
        }
    }

    public record ClinicServiceRequest(
            int customerId,
            Integer employeeId,
            String vehicleRegistration,
            String tireDescription,
            String serviceDescription,
            String serviceDate,
            BigDecimal serviceCharge,
            BigDecimal amountPaid,
            BigDecimal serviceChargeDue,
            String serviceStatus) {

        ClinicService toService() {
            LocalDateTime parsedDate;
            try {
                parsedDate = serviceDate == null || serviceDate.isBlank()
                        ? LocalDateTime.now()
                        : LocalDateTime.parse(serviceDate);
            } catch (DateTimeParseException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Service date must use yyyy-MM-ddTHH:mm or yyyy-MM-ddTHH:mm:ss.", exception);
            }

            ClinicService service = new ClinicService();
            service.setCustomerId(customerId);
            service.setEmployeeId(employeeId);
            service.setVehicleRegistration(vehicleRegistration);
            service.setTireDescription(tireDescription);
            service.setServiceDescription(serviceDescription);
            service.setServiceDate(parsedDate);
            service.setServiceCharge(serviceCharge);
            service.setAmountPaid(amountPaid);
            service.setServiceChargeDue(serviceChargeDue);
            service.setServiceStatus(serviceStatus);
            return service;
        }
    }
}
