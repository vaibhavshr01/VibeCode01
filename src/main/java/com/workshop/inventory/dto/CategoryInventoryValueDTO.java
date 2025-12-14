package com.workshop.inventory.dto;

import java.math.BigDecimal;

public class CategoryInventoryValueDTO {

    private String categoryName;
    private Long totalQuantity;
    private BigDecimal totalValue;

    public CategoryInventoryValueDTO() {
    }

    public CategoryInventoryValueDTO(String categoryName, Long totalQuantity, BigDecimal totalValue) {
        this.categoryName = categoryName;
        this.totalQuantity = totalQuantity;
        this.totalValue = totalValue;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
}
