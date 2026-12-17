package com.shopeinfach.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long cartId,
        String guestToken,
        List<CartItemResponse> items,
        Integer totalQuantity,
        BigDecimal subTotal
) { }
