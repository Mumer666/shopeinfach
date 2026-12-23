
package com.shopeinfach.wishlist.service;

import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.repository.ProductRepository;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.wishlist.entity.Wishlist;
import com.shopeinfach.wishlist.entity.WishlistItem;
import com.shopeinfach.wishlist.repository.WishlistItemRepository;
import com.shopeinfach.wishlist.repository.WishlistRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WishlistService {

    private final UserRepository userRepository;
    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final WishlistItemRepository wishlistItemRepository;

    public WishlistService(
            UserRepository userRepository,
            WishlistRepository wishlistRepository,
            ProductRepository productRepository,
            WishlistItemRepository wishlistItemRepository
    ) {
        this.userRepository = userRepository;
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.wishlistItemRepository = wishlistItemRepository;
    }

    public Wishlist getWishlist(Long userId) {
        User user = checkIfValidUser(userId);

        return wishlistRepository.findByUser_Id(userId)
                .orElseGet(() -> createNewWishlist(user));
    }

    private Wishlist createNewWishlist(User user) {
        Wishlist wishlist = new Wishlist(user);
        return wishlistRepository.save(wishlist);
    }

    private User checkIfValidUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found for id: " + userId
                        )
                );
    }

    public Product checkIfValidProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Product not found for id: " + productId
                        )
                );

        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is not active.");
        }

        return product;
    }

    public Wishlist addProductToWishlist(Long userId, Long productId) {
        Product product = checkIfValidProduct(productId);
        Wishlist wishlist = getWishlist(userId);

        if (wishlistItemRepository
                .existsByWishlist_IdAndProduct_Id(
                        wishlist.getId(),
                        product.getId()
                )) {
            return wishlist;
        }

        WishlistItem wishlistItem = new WishlistItem(wishlist, product);
        WishlistItem savedItem = wishlistItemRepository.save(wishlistItem);

        wishlist.addWishlistItem(savedItem);

        return wishlist;
    }

    public Wishlist removeProductFromWishlist(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Product not found for id: " + productId
                        )
                );

        Wishlist wishlist = getWishlist(userId);

        WishlistItem wishlistItem = wishlistItemRepository
                .findByWishlist_IdAndProduct_Id(
                        wishlist.getId(),
                        product.getId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product does not exist in wishlist"
                        )
                );

        wishlistItemRepository.delete(wishlistItem);
        wishlist.removeWishlistItem(wishlistItem);

        return wishlist;
    }

    public Wishlist clearWishlist(Long userId) {
        Wishlist wishlist = getWishlist(userId);

        wishlist.getWishlistItems().clear();

        return wishlist;
    }
}
