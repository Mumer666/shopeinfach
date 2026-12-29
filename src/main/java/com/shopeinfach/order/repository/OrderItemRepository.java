package com.shopeinfach.order.repository;

import com.shopeinfach.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder_Id(Long orderId);
    List<OrderItem> findByProductVariant_Id(Long productVariantId);
    boolean existsByOrder_IdAndProductVariant_Id(Long orderId, Long productVariantId);
    Long countByOrder_Id(Long orderId);
}
