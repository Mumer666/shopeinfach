package com.shopeinfach.cart.repository;

import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findCartItemsByCart_Id(Long cartId);
    Optional<CartItem> findCartItemsByProductVariant_Id(Long productVariantId);
    
    Optional<CartItem> findCartItemsByCart_IdAndProductVariant_Id(Long cartId, Long productVariantId);
    
    boolean existsByCart_IdAndProductVariant_Id(Long cartId, Long productVariantId);

    void deleteCartItemsByCart_IdAndProductVariant_Id(Long cartId, Long productVariantId);
    
    
}
