package com.shopeinfach.wishlist.dto;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long productId,
        String name,
        BigDecimal startingPrice,
        String primaryImageUrl,
        boolean active
) {
}
