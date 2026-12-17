package com.shopeinfach.cart;

import com.shopeinfach.cart.dto.CartItemResponse;
import com.shopeinfach.cart.dto.CartResponse;
import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.cart.service.CartService;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping
    public ResponseEntity<CartResponse> getUserCart(Authentication authentication) {
        Long userId = getAuthenticatedUserId(authentication);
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
