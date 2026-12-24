package com.shopeinfach.wishlist.service;

import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.entity.ProductImage;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.wishlist.dto.ProductSummaryResponse;
import com.shopeinfach.wishlist.dto.WishlistItemResponse;
import com.shopeinfach.wishlist.dto.WishlistResponse;
import com.shopeinfach.wishlist.entity.Wishlist;
import com.shopeinfach.wishlist.entity.WishlistItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class WishlistFacade {
    private final WishlistService wishlistService;

    public WishlistFacade(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    public WishlistResponse createWishlist(Long userId){
        Wishlist wishlist = wishlistService.clearWishlist(userId);

        return mapToWishlistResponse(wishlist);
    }

    public WishlistResponse addProductToWishlist(Long userId, Long productId){
        Wishlist wishlist = wishlistService.addProductToWishlist(userId, productId);
        return mapToWishlistResponse(wishlist);
    }

    public WishlistResponse removeProductFromWishlist(Long userId, Long productId){
        Wishlist wishlist = wishlistService.removeProductFromWishlist(userId, productId);
        return mapToWishlistResponse(wishlist);
    }

    public WishlistResponse clearWishlist(Long userId){
        Wishlist wishlist = wishlistService.clearWishlist(userId);
        return mapToWishlistResponse(wishlist);
    }

    //---------------------------------------------------
    //            Response Mapping Methods
    //---------------------------------------------------

    private WishlistResponse mapToWishlistResponse(Wishlist wishlist) {

        List<WishlistItemResponse> items = wishlist.getWishlistItems()
                .stream()
                .map(this::mapToWishlistItemResponse)
                .toList();

        return new  WishlistResponse(
                wishlist.getId(),
                items
        );
    }

    private WishlistItemResponse mapToWishlistItemResponse(WishlistItem wishlistItem) {
        Product product = wishlistItem.getProduct();
        return new WishlistItemResponse(
                wishlistItem.getId(),
                mapToProductSummaryResponse(product),
                wishlistItem.getCreatedAt()
        );
    }

    private ProductSummaryResponse mapToProductSummaryResponse(Product product) {
        return new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                getStartingPrice(product),
                getPrimaryImageUrl(product),
                product.isActive()
        );
    }

    private BigDecimal getStartingPrice(Product product) {

        return product.getProductVariants()
                .stream()
                .filter(ProductVariant::isActive)
                .map(ProductVariant::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(null);
    }

    private String getPrimaryImageUrl(Product product) {

        List<ProductImage> images = product.getProductImages();

        return images.stream()
                .filter(ProductImage::isPrimaryImage)
                .min(Comparator.comparingInt(ProductImage::getDisplayOrder))
                .or(() -> images.stream()
                        .min(Comparator.comparingInt(
                                ProductImage::getDisplayOrder)))
                .map(ProductImage::getImageUrl)
                .orElse(null);
    }
}
