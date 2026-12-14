package com.shopeinfach.catalog.entity;

import com.shopeinfach.inventory.entity.Inventory;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_variants")
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(nullable = false, name = "updated_at")
    private LocalDateTime updatedAt;

    public ProductVariant() {}

    public ProductVariant(Product product, String sku, BigDecimal price) {
        this.product = product;
        this.sku = sku;
        this.price = price;
    }

    @OneToMany(mappedBy = "productVariant", fetch = FetchType.LAZY)
    private List<ProductImage> productImages = new ArrayList<>();

    @OneToMany(mappedBy = "productVariant",  fetch = FetchType.LAZY)
    private List<VariantAttribute> variantAttributes = new ArrayList<>();

    @OneToOne(mappedBy = "productVariant", fetch = FetchType.LAZY)
    private Inventory inventory;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<ProductImage> getProductImages() {
        return productImages;
    }

    public List<VariantAttribute> getVariantAttributes() {
        return variantAttributes;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void addProductImage(ProductImage productImage) {
        this.productImages.add(productImage);
        productImage.setProductVariant(this);
        productImage.setProduct(this.getProduct());
    }

    public void addVariantAttribute(VariantAttribute variantAttribute) {
        this.variantAttributes.add(variantAttribute);
        variantAttribute.setProductVariant(this);
    }


    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
        if(inventory != null && inventory.getProductVariant() != null) {
            inventory.setProductVariant(this);
        }
    }
}
