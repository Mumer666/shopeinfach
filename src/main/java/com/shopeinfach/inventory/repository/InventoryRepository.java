package com.shopeinfach.inventory.repository;

import com.shopeinfach.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Inventory findByProductVariant_Id(Long productVariantId);
    boolean existsByProductVariant_Id(Long productVariantId);

    List<Inventory> findByAvailableQuantityGreaterThanEqual(Integer quantity);
    List<Inventory> findByAvailableQuantityLessThanEqual(Integer quantity);
}
