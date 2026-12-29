package com.shopeinfach.order.repository;

import com.shopeinfach.order.entity.AddressType;
import com.shopeinfach.order.entity.OrderAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {

    List<OrderAddress> findByOrder_Id(Long orderId);
    Optional<OrderAddress> findByOrder_IdAndAddressType(Long orderId, AddressType addressType);

    boolean existsByOrder_IdAndAddressType(Long orderId, AddressType addressType);
}
