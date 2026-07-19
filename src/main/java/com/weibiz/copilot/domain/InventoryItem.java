package com.weibiz.copilot.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "inventory_item")
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sku;
    private String name;
    private String category;
    private int stockQuantity;
    private BigDecimal averageDailySales;
    private BigDecimal costPrice;
    private BigDecimal salePrice;

    protected InventoryItem() {
    }

    public InventoryItem(String sku, String name, String category, int stockQuantity,
                         BigDecimal averageDailySales, BigDecimal costPrice, BigDecimal salePrice) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.averageDailySales = averageDailySales;
        this.costPrice = costPrice;
        this.salePrice = salePrice;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public BigDecimal getAverageDailySales() {
        return averageDailySales;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }
}
