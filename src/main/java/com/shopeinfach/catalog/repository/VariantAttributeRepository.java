package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.entity.VariantAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VariantAttributeRepository extends JpaRepository<VariantAttribute, Long> {

    List<VariantAttribute> findByProductVariant_Id(Long productVariantId);

    boolean existsByAttributeName(String attributeName);

    void deleteByProductVariant_Id(Long productVariantId);

}
