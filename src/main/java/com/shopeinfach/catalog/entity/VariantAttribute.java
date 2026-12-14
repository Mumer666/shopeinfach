package com.shopeinfach.catalog.entity;


import jakarta.persistence.*;
import org.springframework.stereotype.Component;

@Entity
@Table(name = "variant_attributes",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_variant_attribute",
                columnNames = {"variant_id", "attribute_name"}
        )
    })
public class VariantAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant productVariant;

    @Column(name = "attribute_name", length = 100, unique = true)
    private String attributeName;

    @Column(name = "attribute_value", nullable = false, length = 150)
    private String attributeValue;

    public VariantAttribute() {}

    public VariantAttribute(ProductVariant productVariant, String attributeName, String attributeValue) {
        this.productVariant = productVariant;
        this.attributeName = attributeName;
        this.attributeValue = attributeValue;
    }

    public Long getId() {
        return id;
    }

    public ProductVariant getProductVariant() {
        return productVariant;
    }

    public void setProductVariant(ProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
}
