package com.shopeinfach.wishlist.dto;

import java.util.List;

public record WishlistResponse(
        Long wishlistId,
        List<WishlistItemResponse> wishlistItemResponse
) {
}
