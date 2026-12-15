package com.shopeinfach.inventory.repository;

import com.shopeinfach.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductVariant_Id(Long productVariantId);
    boolean existsByProductVariant_Id(Long productVariantId);

    List<Inventory> findByAvailableQuantityGreaterThanEqual(Integer quantity);
    List<Inventory> findByAvailableQuantityLessThanEqual(Integer quantity);
}
