
package com.autoxpress.controller;

import com.autoxpress.model.Report;
import com.autoxpress.repository.ReportRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportRepository reportRepository;

    public ReportController(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @GetMapping
    public Map<String, Report> getAllReports() {

        Map<String, Report> reports = new LinkedHashMap<>();

        reports.put("sales", reportRepository.getSalesReport());
        reports.put("inventory", reportRepository.getInventoryReport());
        reports.put("customers", reportRepository.getCustomerReport());
        reports.put("clinic", reportRepository.getClinicReport());
        reports.put("suppliers", reportRepository.getSupplierReport());
        reports.put("imports", reportRepository.getImportReport());

        return reports;
    }

    @GetMapping("/sales")
    public Report getSalesReport() {
        return reportRepository.getSalesReport();
    }

    @GetMapping("/inventory")
    public Report getInventoryReport() {
        return reportRepository.getInventoryReport();
    }

    @GetMapping("/customers")
    public Report getCustomerReport() {
        return reportRepository.getCustomerReport();
    }

    @GetMapping("/clinic")
    public Report getClinicReport() {
        return reportRepository.getClinicReport();
    }

    @GetMapping("/suppliers")
    public Report getSupplierReport() {
        return reportRepository.getSupplierReport();
    }

    @GetMapping("/imports")
    public Report getImportReport() {
        return reportRepository.getImportReport();
    }
}
