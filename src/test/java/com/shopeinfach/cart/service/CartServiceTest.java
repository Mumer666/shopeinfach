package com.shopeinfach.cart.service;


import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.cart.repository.CartItemRepository;
import com.shopeinfach.cart.repository.CartRepository;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.repository.ProductVariantRepository;
import com.shopeinfach.common.exception.GuestCartExpiredException;
import com.shopeinfach.common.exception.InsufficientStockException;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.inventory.entity.Inventory;
import com.shopeinfach.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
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

    private final String GUEST_TOKEN = "guest-token-123";


    private Cart createGuestCart(){
        Cart cart = spy(new Cart(GUEST_TOKEN));

        doReturn(1L).when(cart).getId();

        return cart;
    }


    private ProductVariant createProductVariant(){
        ProductVariant productVariant = mock(ProductVariant.class);
        lenient().when(productVariant.getId()).thenReturn(10L);
        lenient().when(productVariant.isActive()).thenReturn(true);
        return productVariant;
    }

    private void mockInventory(int availableQuantity){
        Inventory inventory = mock(Inventory.class);

        lenient().when(inventory.getAvailableQuantity()).thenReturn(availableQuantity);
        lenient().when(inventoryRepository.findByProductVariant_Id(10L)).thenReturn(Optional.of(inventory));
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


        assertThatThrownBy(() -> cartService.addItemToCart(cart, 10L, 30)).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldRejectExpiredGuestCart() {

        Cart cart = new Cart(GUEST_TOKEN);

        cart.setExpiryDate(
                LocalDateTime.now().minusDays(1)
        );

        when(cartRepository.findByGuestToken(GUEST_TOKEN))
                .thenReturn(Optional.of(cart));

        assertThatThrownBy(() ->
                cartService.getGuestCart(GUEST_TOKEN)
        )
                .isInstanceOf(GuestCartExpiredException.class)
                .hasMessage("Guest cart has expired");

        verify(cartRepository).findByGuestToken(GUEST_TOKEN);
    }

    @Test
    public void shouldRejectGuestCartItemsWhenStockIsInsufficient() {
        Cart cart = createGuestCart();
        cart.setExpiryDate(LocalDateTime.now().plusDays(10));
        when(cartRepository.findByGuestToken(GUEST_TOKEN)).thenReturn(Optional.of(cart));
        ProductVariant productVariant = createProductVariant();
        when(productVariantRepository.findById(productVariant.getId())).thenReturn(Optional.of(productVariant));
        mockInventory(5);
        Inventory inventory = inventoryRepository.findByProductVariant_Id(productVariant.getId()).orElse(null);
        assertThatThrownBy(() -> cartService.addItemToGuestCart(cart.getGuestToken(),productVariant.getId(),10))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock. Available quantity: " + inventory.getAvailableQuantity());


    }

    @Test
    public void shouldRejectUpdatingItemFromAnotherCart()
    {
        Cart cart1 = spy(new Cart("guest1"));
        Cart cart2 = spy(new Cart("guest2"));
        cart1.setExpiryDate(LocalDateTime.now().plusDays(10));
        cart2.setExpiryDate(LocalDateTime.now().plusDays(10));

        lenient().doReturn(1L).when(cart1).getId();
        lenient().doReturn(2L).when(cart2).getId();

        lenient().when(cartRepository.findByGuestToken(cart1.getGuestToken())).thenReturn(Optional.of(cart1));
        lenient().when(cartRepository.findByGuestToken(cart2.getGuestToken())).thenReturn(Optional.of(cart2));

        ProductVariant productVariant = createProductVariant();



        lenient().when(productVariantRepository.findById(productVariant.getId())).thenReturn(Optional.of(productVariant));

        mockInventory(10);
        CartItem cartItem1 = spy(new CartItem(cart1, productVariant, 1));
        CartItem cartItem2 = spy(new CartItem(cart2, productVariant, 2));

        lenient().doReturn(11L).when(cartItem1).getId();
        lenient().doReturn(21L).when(cartItem2).getId();

        lenient().when(cartItemRepository.findById(cartItem1.getId())).thenReturn(Optional.of(cartItem1));
        lenient().when(cartItemRepository.findById(cartItem2.getId())).thenReturn(Optional.of(cartItem2));

        assertThatThrownBy(() -> cartService.updateGuestCartItemQuantity(cart1.getGuestToken(),cartItem2.getId(), 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cart item does not belong to this cart");
    }
}
