package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {

    List<Product> findByActiveTrue();
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategory_IdAndActiveTrue(long categoryId);
    List<Product> findByCategory_Id(long categoryId);
    List<Product> findByBrand_IdAndActiveTrue(long brandId);
    List<Product> findByBrand_Id(long brandId);
    boolean existsByNameIgnoreCase(String name);
}
