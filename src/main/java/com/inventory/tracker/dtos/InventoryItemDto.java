package com.inventory.tracker.dtos;

import java.math.BigDecimal;

public class InventoryItemDto {

    private Long id;
    private String productName;
    private String sku;
    private String category;
    private int quantityInStock;
    private int reorderLevel;
    private BigDecimal unitPrice;
    private String status;

    public InventoryItemDto() {
    }

    public InventoryItemDto(Long id, String productName, String sku, String category,
                            int quantityInStock, int reorderLevel,
                            BigDecimal unitPrice, String status) {
        this.id = id;
        this.productName = productName;
        this.sku = sku;
        this.category = category;
        this.quantityInStock = quantityInStock;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(int quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
