package com.shopeinfach.wishlist.repository;

import com.shopeinfach.wishlist.entity.WishlistItem;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByWishlist_Id(Long wishlistId);

    Optional<WishlistItem> findByWishlist_IdAndProduct_Id(Long wishlistId, Long productId);

    boolean existsByWishlist_IdAndProduct_Id(Long wishlist_id, Long product_id);

    void deleteByWishlist_IdAndProduct_Id(Long wishlist_id, Long product_id);
}
