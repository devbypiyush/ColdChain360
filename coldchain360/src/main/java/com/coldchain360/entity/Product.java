
package com.coldchain360.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 100)
    private String productName;

    @Column(length = 100)
    private String category;

    @Column(length = 30)
    private String unit;

    private BigDecimal minStorageTemp;

    private BigDecimal maxStorageTemp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    public Product() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getMinStorageTemp() {
        return minStorageTemp;
    }

    public void setMinStorageTemp(BigDecimal minStorageTemp) {
        this.minStorageTemp = minStorageTemp;
    }

    public BigDecimal getMaxStorageTemp() {
        return maxStorageTemp;
    }

    public void setMaxStorageTemp(BigDecimal maxStorageTemp) {
        this.maxStorageTemp = maxStorageTemp;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }
}
