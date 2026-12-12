package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    ProductVariant findBySku(String sku);

    List<ProductVariant> findAllByProduct_Id(Long product_id);

    List<ProductVariant> findByActiveTrue();

    boolean existsBySku(String sku);
}
