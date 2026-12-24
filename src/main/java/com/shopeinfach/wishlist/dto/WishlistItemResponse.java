package com.shopeinfach.wishlist.dto;

import java.time.LocalDateTime;

public record WishlistItemResponse(
    Long wishlistItemId,
    ProductSummaryResponse productSummaryResponse,
    LocalDateTime addedAt
) {
}
