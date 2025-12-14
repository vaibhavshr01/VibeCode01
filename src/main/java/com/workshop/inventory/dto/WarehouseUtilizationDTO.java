package com.workshop.inventory.dto;

import java.math.BigDecimal;

public class WarehouseUtilizationDTO {

    private String warehouseName;
    private String location;
    private Long totalItemsStored;
    private Integer warehouseCapacity;
    private Double utilizationPercentage;
    private Long uniqueProductCount;
    private BigDecimal totalInventoryValue;

    public WarehouseUtilizationDTO() {
    }

    public WarehouseUtilizationDTO(String warehouseName, String location, Long totalItemsStored,
                                    Integer warehouseCapacity, Double utilizationPercentage,
                                    Long uniqueProductCount, BigDecimal totalInventoryValue) {
        this.warehouseName = warehouseName;
        this.location = location;
        this.totalItemsStored = totalItemsStored;
        this.warehouseCapacity = warehouseCapacity;
        this.utilizationPercentage = utilizationPercentage;
        this.uniqueProductCount = uniqueProductCount;
        this.totalInventoryValue = totalInventoryValue;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getTotalItemsStored() {
        return totalItemsStored;
    }

    public void setTotalItemsStored(Long totalItemsStored) {
        this.totalItemsStored = totalItemsStored;
    }

    public Integer getWarehouseCapacity() {
        return warehouseCapacity;
    }

    public void setWarehouseCapacity(Integer warehouseCapacity) {
        this.warehouseCapacity = warehouseCapacity;
    }

    public Double getUtilizationPercentage() {
        return utilizationPercentage;
    }

    public void setUtilizationPercentage(Double utilizationPercentage) {
        this.utilizationPercentage = utilizationPercentage;
    }

    public Long getUniqueProductCount() {
        return uniqueProductCount;
    }

    public void setUniqueProductCount(Long uniqueProductCount) {
        this.uniqueProductCount = uniqueProductCount;
    }

    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }

    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }
}
