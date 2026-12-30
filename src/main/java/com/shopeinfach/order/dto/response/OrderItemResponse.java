package com.shopeinfach.order.dto.response;


import java.math.BigDecimal;

public record OrderItemResponse(
        Long orderItemId,
        Long variantId,
        String productName,
        String variantName,
        String imageUrl,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
