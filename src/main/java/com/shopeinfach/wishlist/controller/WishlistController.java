package com.shopeinfach.wishlist.controller;

import com.shopeinfach.wishlist.dto.AddWishlistItemRequest;
import com.shopeinfach.wishlist.dto.WishlistResponse;
import com.shopeinfach.wishlist.service.WishlistFacade;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {
    private final WishlistFacade  wishlistFacade;

    public WishlistController(WishlistFacade wishlistFacade) {
        this.wishlistFacade = wishlistFacade;
    }

    @GetMapping
    public ResponseEntity<WishlistResponse> getWishlist(
            @AuthenticationPrincipal Long userId
    ) {
        WishlistResponse wishlistResponse = wishlistFacade.createWishlist(userId);
        return ResponseEntity.ok(wishlistResponse);
    }

    @PostMapping("/items")
    public ResponseEntity<WishlistResponse> addProductToWishlist(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody AddWishlistItemRequest request
            ){
        WishlistResponse wishlistResponse = wishlistFacade.addProductToWishlist(userId, request.productId());
        return ResponseEntity.ok(wishlistResponse);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<WishlistResponse> deleteProductFromWishlist(
            @AuthenticationPrincipal Long userId,
            @PathVariable("productId") Long productId
    ){
        WishlistResponse wishlistResponse = wishlistFacade.removeProductFromWishlist(userId, productId);

        return ResponseEntity.ok(wishlistResponse);
    }

    @DeleteMapping("/items")
    public ResponseEntity<WishlistResponse> clearWishlist(
            @AuthenticationPrincipal Long userId
    ){
        WishlistResponse wishlistResponse = wishlistFacade.clearWishlist(userId);
        return ResponseEntity.ok(wishlistResponse);
    }
}
