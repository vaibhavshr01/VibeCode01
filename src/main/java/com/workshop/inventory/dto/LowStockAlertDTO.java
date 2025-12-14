package com.workshop.inventory.dto;

public class LowStockAlertDTO {

    private String productSku;
    private String productName;
    private String warehouseName;
    private Integer currentQuantity;
    private Integer reorderLevel;
    private Integer recommendedOrderQuantity;

    public LowStockAlertDTO() {
    }

    public LowStockAlertDTO(String productSku, String productName, String warehouseName,
                            Integer currentQuantity, Integer reorderLevel, Integer recommendedOrderQuantity) {
        this.productSku = productSku;
        this.productName = productName;
        this.warehouseName = warehouseName;
        this.currentQuantity = currentQuantity;
        this.reorderLevel = reorderLevel;
        this.recommendedOrderQuantity = recommendedOrderQuantity;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public Integer getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(Integer currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Integer getRecommendedOrderQuantity() {
        return recommendedOrderQuantity;
    }

    public void setRecommendedOrderQuantity(Integer recommendedOrderQuantity) {
        this.recommendedOrderQuantity = recommendedOrderQuantity;
    }
}
