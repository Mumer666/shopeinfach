package com.shopeinfach.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
    Long cartItemId,
    Long variantId,
    String productName,
    String sku,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal
) { }
