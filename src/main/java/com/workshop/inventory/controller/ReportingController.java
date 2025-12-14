package com.workshop.inventory.controller;

import com.workshop.inventory.dto.CategoryInventoryValueDTO;
import com.workshop.inventory.dto.LowStockAlertDTO;
import com.workshop.inventory.dto.TopProductDTO;
import com.workshop.inventory.dto.WarehouseUtilizationDTO;
import com.workshop.inventory.service.ReportingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    @Autowired
    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/inventory-value-by-category")
    public ResponseEntity<List<CategoryInventoryValueDTO>> getInventoryValueByCategory() {
        return ResponseEntity.ok(reportingService.getInventoryValueByCategory());
    }

    @GetMapping("/low-stock-alerts")
    public ResponseEntity<List<LowStockAlertDTO>> getLowStockAlerts() {
        return ResponseEntity.ok(reportingService.getLowStockAlerts());
    }

    @GetMapping("/warehouse-utilization")
    public ResponseEntity<List<WarehouseUtilizationDTO>> getWarehouseUtilization() {
        return ResponseEntity.ok(reportingService.getWarehouseUtilization());
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<TopProductDTO>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportingService.getTopProducts(limit));
    }
}
