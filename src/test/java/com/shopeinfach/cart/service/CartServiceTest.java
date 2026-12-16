package com.shopeinfach.cart.service;


import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.cart.repository.CartItemRepository;
import com.shopeinfach.cart.repository.CartRepository;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.repository.ProductVariantRepository;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.inventory.entity.Inventory;
import com.shopeinfach.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductVariantRepository productVariantRepository;
    @Mock
    private InventoryRepository inventoryRepository;


    @InjectMocks
    CartService cartService;


    //------------------------------------------
    //         Private Helper Method
    //------------------------------------------


    private Cart createGuestCart(){
        Cart cart = spy(new Cart("guest-token-123"));

        doReturn(1L).when(cart).getId();

        return cart;
    }


    private ProductVariant createProductVariant(){
        ProductVariant productVariant = mock(ProductVariant.class);
        when(productVariant.getId()).thenReturn(10L);
        when(productVariant.isActive()).thenReturn(true);
        return productVariant;
    }

    private void mockInventory(int availableQuantity){
        Inventory inventory = mock(Inventory.class);

        when(inventory.getAvailableQuantity()).thenReturn(availableQuantity);
        when(inventoryRepository.findByProductVariant_Id(10L)).thenReturn(Optional.of(inventory));
    }


    @Test
    public void shouldCreateCart() {
        when(cartRepository.save(any(Cart.class))).thenAnswer(i -> i.getArgument(0));

        Cart cart = cartService.createGuestCart();

        assertThat(cart).isNotNull();
        assertThat(cart.getUser()).isNull();

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    public void shouldAddItemToCart() {
        Cart cart = createGuestCart();
        ProductVariant productVariant = createProductVariant();

        when(productVariantRepository.findById(productVariant.getId())).thenReturn(Optional.of(productVariant));
        when(cartItemRepository.findCartItemsByCart_IdAndProductVariant_Id(cart.getId(), productVariant.getId())).thenReturn(Optional.empty());

        mockInventory(5);

        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(i -> i.getArgument(0));
        CartItem cartItem = cartService.addItemToCart(cart, 10L, 3);

        assertThat(cartItem).isNotNull();
        assertThat(cartItem.getProductVariant()).isEqualTo(productVariant);
        verify(cartItemRepository).save(any(CartItem.class));

    }

    @Test
    public void shouldUpdateTheQuantityOfTheCartItem() {
        Cart cart = createGuestCart();
        ProductVariant productVariant = createProductVariant();

        when(productVariantRepository.findById(productVariant.getId())).thenReturn(Optional.of(productVariant));
        CartItem existingCartItem = new CartItem(cart, productVariant, 1);

        when(cartItemRepository.findCartItemsByCart_IdAndProductVariant_Id(cart.getId(), productVariant.getId())).thenReturn(Optional.of(existingCartItem));
        mockInventory(10);

        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(i -> i.getArgument(0));

        CartItem cartItem = cartService.addItemToCart(cart, 10L, 2);

        assertThat(cartItem).isNotNull();
        assertThat(cartItem.getProductVariant()).isEqualTo(productVariant);
        assertThat(cartItem.getQuantity()).isEqualTo(3);
        verify(cartItemRepository).save(any(CartItem.class));


    }

    @Test
    public void shouldRejectTheCartItemWhenStockIsInsufficient() {
        Cart cart = createGuestCart();
        ProductVariant productVariant = createProductVariant();

        when(productVariantRepository.findById(productVariant.getId())).thenReturn(Optional.of(productVariant));


        mockInventory(10);


        assertThatThrownBy(() -> cartService.addItemToCart(cart, 10L, 30)).isInstanceOf(IllegalArgumentException.class);
    }
}
