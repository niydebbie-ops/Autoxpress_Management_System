
package com.autoxpress.controller;

import com.autoxpress.model.ClinicService;
import com.autoxpress.repository.ClinicServiceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    @PutMapping("/{serviceId}")
    public void updateService(@PathVariable int serviceId, @RequestBody ClinicService service) {
        if (service.getServiceDate() == null || service.getServiceCharge() == null
                || service.getServiceCharge().signum() < 0
                || !clinicServiceRepository.update(serviceId, service)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clinic service could not be updated.");
        }
    }
}
