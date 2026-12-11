package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BrandRepository extends JpaRepository<Brand,Long> {

    List<Brand> findByNameIgnoreCase(String name);
    boolean existsByName(String name);
    List<Brand> findByActiveTrue();
}
