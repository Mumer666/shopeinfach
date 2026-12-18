package com.shopeinfach.cart.controller;

import com.shopeinfach.cart.dto.AddCartItemRequest;
import com.shopeinfach.cart.dto.CartItemResponse;
import com.shopeinfach.cart.dto.CartResponse;
import com.shopeinfach.cart.dto.UpdateCartItemRequest;
import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.cart.service.CartService;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(CartService cartService, UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    // =========================
    // REGISTERED CUSTOMER APIs
    // =========================

    @GetMapping
    public ResponseEntity<CartResponse> getUserCart(Authentication authentication) {
        Long userId = getAuthenticatedUserId(authentication);
        Cart cart = cartService.getOrCreateUserCart(userId);

        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItemToUserCart(
            Authentication authentication, @Valid @RequestBody AddCartItemRequest addCartItemRequest) {
        Long  userId = getAuthenticatedUserId(authentication);
        cartService.addItemToUserCart(userId, addCartItemRequest.variantId(), addCartItemRequest.quantity());
        Cart cart = cartService.getOrCreateUserCart(userId);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> updateUserCartItem(
            Authentication authentication,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request
            ){
        Long  userId = getAuthenticatedUserId(authentication);
        cartService.updateUserCartItemQuantity(userId,  cartItemId, request.quantity());
        Cart cart = cartService.getOrCreateUserCart(userId);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> deleteUserCartItem(
            Authentication authentication,
            @PathVariable Long cartItemId
    ){
        Long  userId = getAuthenticatedUserId(authentication);
        cartService.removeUserCartItem(userId, cartItemId);
        Cart cart = cartService.getOrCreateUserCart(userId);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    // =========================
    // GUEST CUSTOMER APIs
    // =========================

    @PostMapping("/guest")
    public ResponseEntity<CartResponse> createGuestCart(){
        Cart cart = cartService.createGuestCart();
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToCartResponse(cart));
    }

    @GetMapping("/guest")
    public ResponseEntity<CartResponse> getGuestCart(
            @RequestHeader("X-Guest-Token") String guestToken
    ){
        Cart cart = cartService.getGuestCart(guestToken);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @PostMapping("/guest/items")
    public ResponseEntity<CartResponse> addGuestItemToCart(
            @RequestHeader("X-Guest-Token") String guestToken,
            @Valid @RequestBody AddCartItemRequest addCartItemRequest
    )
    {
        cartService.addItemToGuestCart(guestToken,
                addCartItemRequest.variantId(),
                addCartItemRequest.quantity());
        Cart cart = cartService.getGuestCart(guestToken);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @PutMapping("/guest/items/{cartItemId}")
    public ResponseEntity<CartResponse> updateGuestCartItem(
            @RequestHeader("X-Guest-Token") String guestToken,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ){
        cartService.updateGuestCartItemQuantity(guestToken, cartItemId, request.quantity());
        Cart cart = cartService.getGuestCart(guestToken);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    @DeleteMapping("/guest/items/{cartItemId}")
    public ResponseEntity<CartResponse> deleteGuestCartItem(
            @PathVariable Long cartItemId,
            @RequestHeader("X-Guest-Token") String guestToken
    ){
        cartService.removeGuestCartItem(guestToken, cartItemId);
        Cart cart = cartService.getGuestCart(guestToken);
        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    // =========================
    // GUEST CART MERGE
    // =========================

    @PostMapping("/merge")
    public ResponseEntity<CartResponse> mergeGuestCart(
            Authentication authentication,
            @RequestHeader("X-Guest-Token") String guestToken
    ) {
        Long userId = getAuthenticatedUserId(authentication);
        cartService.mergeGuestCartIntoUserCart(userId, guestToken);
        Cart cart = cartService.getOrCreateUserCart(userId);

        return ResponseEntity.ok(mapToCartResponse(cart));
    }

    //------------------------------------------------------
    //               Private Helper Methods
    //------------------------------------------------------
    private Long getAuthenticatedUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new EntityNotFoundException("User not found"));

        return user.getId();
    }

    private CartResponse mapToCartResponse(Cart cart) {

        List<CartItemResponse> items = cart.getCartItems().stream().map(this::mapToCartItemResponse).toList();
        Integer totalQuantity = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal subTotal = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getGuestToken(),
                items,
                totalQuantity,
                subTotal
        );

    }

    private CartItemResponse mapToCartItemResponse(CartItem cartItem) {
        ProductVariant productVariant = cartItem.getProductVariant();
        BigDecimal unitPrice = productVariant.getPrice();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return new CartItemResponse(
                cartItem.getId(),
                productVariant.getId(),
                productVariant.getProduct().getName(),
                productVariant.getSku(),
                cartItem.getQuantity(),
                productVariant.getPrice(),
                lineTotal);
    }
}
