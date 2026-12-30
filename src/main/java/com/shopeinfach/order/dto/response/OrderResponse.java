package com.shopeinfach.order.dto.response;

import com.shopeinfach.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        String orderNumber,
        String customerEmail,
        OrderStatus status,
        List<OrderItemResponse> items,
        OrderAddressResponse shippingAddress,
        OrderAddressResponse billingAddress,
        BigDecimal subtotal,
        BigDecimal shippingAmount,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String currency,
        LocalDateTime createdAt
) {
}
