package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProduct_Id(Long productId);
    List<ProductImage> findByProduct_IdAndProductVariantIsNull(Long productId);
    List<ProductImage> findByProductVariant_Id(Long productVariantId);
    List<ProductImage> findByProduct_IdAndPrimaryImageTrue(Long productId);


}
