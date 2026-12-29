package com.shopeinfach.order.repository;

import com.shopeinfach.order.entity.Order;
import com.shopeinfach.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);
    boolean existsByOrderNumber(String orderNumber);
    List<Order> findByUser_Id(Long userId);
    List<Order> findByGuestToken(String guestToken);
    List<Order> findByStatus(OrderStatus orderStatus);
    List<Order> findByUser_IdAndStatus(Long userId, OrderStatus orderStatus);
}
