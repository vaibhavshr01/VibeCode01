package com.workshop.inventory.repository;

import com.workshop.inventory.dto.CategoryInventoryValueDTO;
import com.workshop.inventory.dto.LowStockAlertDTO;
import com.workshop.inventory.dto.TopProductDTO;
import com.workshop.inventory.dto.WarehouseUtilizationDTO;
import com.workshop.inventory.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByProductId(Long productId);
    List<Stock> findByWarehouseId(Long warehouseId);
    Optional<Stock> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("SELECT new com.workshop.inventory.dto.CategoryInventoryValueDTO(" +
           "c.name, " +
           "SUM(s.quantity), " +
           "SUM(s.quantity * p.unitPrice)) " +
           "FROM Stock s " +
           "JOIN s.product p " +
           "JOIN p.category c " +
           "GROUP BY c.id, c.name " +
           "ORDER BY SUM(s.quantity * p.unitPrice) DESC")
    List<CategoryInventoryValueDTO> findInventoryValueByCategory();

    @Query("SELECT new com.workshop.inventory.dto.LowStockAlertDTO(" +
           "p.sku, " +
           "p.name, " +
           "w.name, " +
           "s.quantity, " +
           "s.reorderLevel, " +
           "(s.reorderLevel * 2 - s.quantity)) " +
           "FROM Stock s " +
           "JOIN s.product p " +
           "JOIN s.warehouse w " +
           "WHERE s.quantity <= s.reorderLevel " +
           "ORDER BY w.name, p.name")
    List<LowStockAlertDTO> findLowStockAlerts();

    @Query("SELECT new com.workshop.inventory.dto.WarehouseUtilizationDTO(" +
           "w.name, " +
           "w.location, " +
           "SUM(s.quantity), " +
           "w.capacity, " +
           "(SUM(s.quantity) * 100.0 / w.capacity), " +
           "COUNT(DISTINCT s.product), " +
           "SUM(s.quantity * p.unitPrice)) " +
           "FROM Stock s " +
           "JOIN s.warehouse w " +
           "JOIN s.product p " +
           "GROUP BY w.id, w.name, w.location, w.capacity " +
           "ORDER BY (SUM(s.quantity) * 100.0 / w.capacity) DESC")
    List<WarehouseUtilizationDTO> findWarehouseUtilization();

    @Query("SELECT new com.workshop.inventory.dto.TopProductDTO(" +
           "p.sku, " +
           "p.name, " +
           "c.name, " +
           "SUM(s.quantity), " +
           "COUNT(DISTINCT s.warehouse), " +
           "SUM(s.quantity * p.unitPrice), " +
           "AVG(s.quantity)) " +
           "FROM Stock s " +
           "JOIN s.product p " +
           "JOIN p.category c " +
           "GROUP BY p.id, p.sku, p.name, c.id, c.name " +
           "ORDER BY SUM(s.quantity) DESC")
    List<TopProductDTO> findTopProducts();
}
