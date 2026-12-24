package com.shopeinfach.wishlist.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddWishlistItemRequest(
        @NotNull(message = "product id is required")
        @Positive(message = "product id should be greater than zero")
        Long productId
) {
}
