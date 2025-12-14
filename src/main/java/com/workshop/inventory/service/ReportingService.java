package com.workshop.inventory.service;

import com.workshop.inventory.dto.CategoryInventoryValueDTO;
import com.workshop.inventory.dto.LowStockAlertDTO;
import com.workshop.inventory.dto.TopProductDTO;
import com.workshop.inventory.dto.WarehouseUtilizationDTO;
import com.workshop.inventory.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportingService {

    private final StockRepository stockRepository;

    @Autowired
    public ReportingService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<CategoryInventoryValueDTO> getInventoryValueByCategory() {
        return stockRepository.findInventoryValueByCategory();
    }

    public List<LowStockAlertDTO> getLowStockAlerts() {
        return stockRepository.findLowStockAlerts();
    }

    public List<WarehouseUtilizationDTO> getWarehouseUtilization() {
        return stockRepository.findWarehouseUtilization();
    }

    public List<TopProductDTO> getTopProducts(int limit) {
        List<TopProductDTO> allProducts = stockRepository.findTopProducts();
        return allProducts.stream()
                .limit(limit)
                .toList();
    }
}
