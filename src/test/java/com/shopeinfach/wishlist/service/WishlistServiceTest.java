package com.shopeinfach.wishlist.service;

import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.repository.ProductRepository;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.wishlist.entity.Wishlist;
import com.shopeinfach.wishlist.entity.WishlistItem;
import com.shopeinfach.wishlist.repository.WishlistItemRepository;
import com.shopeinfach.wishlist.repository.WishlistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WishlistServiceTest {
    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WishlistItemRepository wishlistItemRepository;


    @InjectMocks
    private WishlistService wishlistService;


    private User user;
    private Product product;
    private Wishlist wishlist;

    private final Long userId = 1L;
    private final Long productId = 10L;
    private final Long wishlistId = 100L;

    @BeforeEach
    void setUp() {
        user = mock(User.class);
        product = mock(Product.class);
        wishlist = mock(Wishlist.class);

        lenient().when(user.getId()).thenReturn(userId);
        lenient().when(product.getId()).thenReturn(productId);
        lenient().when(product.isActive()).thenReturn(Boolean.TRUE);
        lenient().when(wishlist.getId()).thenReturn(wishlistId);
    }


    @Test
    public void shouldReturnWishlist(){
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(wishlistRepository.findByUser_Id(userId)).thenReturn(Optional.of(wishlist));

        Wishlist resultWishlist = wishlistService.getWishlist(userId);
        assertSame(wishlist, resultWishlist);

        verify(userRepository, times(1)).findById(userId);
        verify(wishlistRepository, times(1)).findByUser_Id(userId);
        verify(wishlistRepository, never()).save(any());


    }

    @Test
    public void shouldAddProductToWishlist(){
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(wishlistRepository.findByUser_Id(userId)).thenReturn(Optional.of(wishlist));
        when(wishlistItemRepository.existsByWishlist_IdAndProduct_Id(wishlistId, productId)).thenReturn(Boolean.FALSE);

        WishlistItem wishlistItem = new WishlistItem(wishlist, product);
        when(wishlistItemRepository.save(any(WishlistItem.class))).thenReturn(wishlistItem);

        Wishlist resultWishlist = wishlistService.addProductToWishlist(userId, productId);
        assertSame(wishlist, resultWishlist);

        verify(productRepository, times(1)).findById(productId);
        verify(wishlistRepository, times(1)).findByUser_Id(userId);
        verify(wishlistItemRepository, times(1)).save(any(WishlistItem.class));
    }

    @Test
    public void shouldRemoveProductFromWishlist(){
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(wishlistItemRepository.existsByWishlist_IdAndProduct_Id(wishlistId, productId)).thenReturn(Boolean.FALSE);

        when(wishlistRepository.findByUser_Id(userId)).thenReturn(Optional.of(wishlist));
        WishlistItem wishlistItem = new  WishlistItem(wishlist, product);

        when(wishlistItemRepository.save(any(WishlistItem.class))).thenReturn(wishlistItem);

        wishlistService.addProductToWishlist(userId, productId);
        when(wishlistItemRepository.findByWishlist_IdAndProduct_Id(wishlistId, productId)).thenReturn(Optional.of(wishlistItem));

        Wishlist resultWishlist = wishlistService.removeProductFromWishlist(userId, productId);
        assertSame(wishlist, resultWishlist);

        verify(wishlistItemRepository).delete(wishlistItem);
        verify(wishlist).removeWishlistItem(wishlistItem);
    }

    @Test
    public void shouldClearWishlist(){
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(wishlistRepository.findByUser_Id(userId)).thenReturn(Optional.of(wishlist));


        Wishlist resultWishlist = wishlistService.clearWishlist(userId);
        assertSame(wishlist, resultWishlist);
    }
}
