package com.shopeinfach.cart.service;


import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.cart.repository.CartItemRepository;
import com.shopeinfach.cart.repository.CartRepository;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.repository.ProductVariantRepository;
import com.shopeinfach.common.exception.GuestCartExpiredException;
import com.shopeinfach.common.exception.InsufficientStockException;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.inventory.entity.Inventory;
import com.shopeinfach.inventory.repository.InventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final InventoryRepository inventoryRepository;

    private static final int GUEST_CART_EXPIRATION_DAYS = 30;

    public  CartService(CartRepository cartRepository, UserRepository userRepository, ProductVariantRepository productVariantRepository, CartItemRepository cartItemRepository, InventoryRepository inventoryRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productVariantRepository = productVariantRepository;
        this.cartItemRepository = cartItemRepository;
        this.inventoryRepository = inventoryRepository;
    }

    //---------------------------------------------------
    //              create/retrieve carts
    //---------------------------------------------------


    public Cart getOrCreateUserCart(Long userId) {
        return cartRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                new EntityNotFoundException("User not found " + userId)
                            );
                    return cartRepository.save(new Cart(user));
                });
    }

    public Cart createGuestCart() {
        String guestToken = UUID.randomUUID().toString();
        Cart cart = new Cart(guestToken);
        cart.setExpiryDate(LocalDateTime.now().plusDays(GUEST_CART_EXPIRATION_DAYS));
        return cartRepository.save(cart);
    }

    public Cart getGuestCart(String guestToken){
        validateGuestToken(guestToken);
        Cart cart = cartRepository.findByGuestToken(guestToken)
                .orElseThrow(() -> new  EntityNotFoundException("Guest token not found " + guestToken));
        if(cart.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new GuestCartExpiredException();
        }

        return cart;
    }


    //--------------------------------------------------
    //               add items to the cart
    //--------------------------------------------------


    public CartItem addItemToUserCart(Long userId, Long productVariantId, int quantity) {

        Cart cart = getOrCreateUserCart(userId);

        return addItemToCart(cart, productVariantId, quantity);
    }

    public CartItem addItemToGuestCart(String guestToken, Long productVariantId, int quantity) {
        Cart cart = getGuestCart(guestToken);
        return addItemToCart(cart, productVariantId, quantity);
    }

    public ProductVariant validateProductVariant(Long productVariantId) {
        ProductVariant productVariant = productVariantRepository.findById(productVariantId)
                .orElseThrow(() -> new EntityNotFoundException("Product variant not found " + productVariantId));
        if(!productVariant.isActive()){
            throw new IllegalArgumentException("Product variant is not active " + productVariantId);
        }
        return productVariant;
    }

    public CartItem addItemToCart(Cart cart, Long productVariantId, int quantity) {

        validateQuantity(quantity);
        ProductVariant productVariant = validateProductVariant(productVariantId);

        CartItem existingCartItem = cartItemRepository.findCartItemsByCart_IdAndProductVariant_Id(cart.getId(),productVariant.getId()).orElse(null);

        int newQuantity =  quantity;

        if(existingCartItem != null){
            newQuantity += existingCartItem.getQuantity();
        }

        validateStock(productVariant, newQuantity);

        if(existingCartItem != null){
            existingCartItem.setQuantity(newQuantity);
            return cartItemRepository.save(existingCartItem);
        }



        CartItem newCartItem = new CartItem(cart, productVariant, quantity);
        cart.addCartItem(newCartItem);

        return cartItemRepository.save(newCartItem);
    }

    //----------------------------------------------
    //             Update Item Quantity
    //----------------------------------------------


    public CartItem updateUserCartItemQuantity  (Long userId, Long cartItemId, int quantity) {
        Cart cart = getExistingUserCart(userId);

        return updateCartItemQuantity(cart, cartItemId, quantity);
    }

    public CartItem updateGuestCartItemQuantity  (String guestToken, Long cartItemId, int quantity) {
        Cart cart = getExistingGuestCart(guestToken);
        return updateCartItemQuantity(cart, cartItemId, quantity);
    }




    public CartItem updateCartItemQuantity(Cart cart, Long cartItemId, int quantity) {

        validateQuantity(quantity);
        CartItem cartItem = getCartItem(cart, cartItemId);
        validateStock(cartItem.getProductVariant(), quantity);

        cartItem.setQuantity(quantity);

        return cartItemRepository.save(cartItem);
    }


    //------------------------------------------------
    //             Remove Item From Cart
    //------------------------------------------------



    public void removeUserCartItem(Long userId, Long cartItemId) {
        Cart cart = getExistingUserCart(userId);
        removeCartItem(cart, cartItemId);
    }

    public void removeGuestCartItem(String guestToken, Long cartItemId) {
        Cart cart = getExistingGuestCart(guestToken);
        removeCartItem(cart, cartItemId);
    }

    public void removeCartItem(Cart cart, Long cartItemId) {
        CartItem cartItem = getCartItem(cart, cartItemId);
        cartItemRepository.deleteCartItemsByCart_IdAndProductVariant_Id(cart.getId(), cartItem.getProductVariant().getId());

    }



    //------------------------------------------------
    //          Merge Guest Cart After Login
    //------------------------------------------------


    public Cart mergeGuestCartIntoUserCart(
            Long userId,
            String guestToken
    ) {

        Cart guestCart = getGuestCart(guestToken);

        Cart userCart = getOrCreateUserCart(userId);

        // Copy the list so we can safely process its items.
        for (CartItem guestCartItem :
                new ArrayList<>(guestCart.getCartItems())) {

            addItemToCart(
                    userCart,
                    guestCartItem.getProductVariant().getId(),
                    guestCartItem.getQuantity()
            );
        }

        // Delete the guest cart after a successful merge.
        cartRepository.delete(guestCart);

        return userCart;
    }

    //-------------------------------------------------
    //               private helper methods
    //-------------------------------------------------

    private Cart getExistingUserCart(Long userId) {
        return cartRepository.findByUser_Id(userId).orElseThrow(() -> new EntityNotFoundException("Cart not found for User" + userId));
    }

    private Cart getExistingGuestCart(String guestToken) {
        return cartRepository.findByGuestToken(guestToken).orElseThrow(() -> new EntityNotFoundException("Cart for Guest not found " + guestToken));
    }

    private void validateGuestToken(String guestToken) {
        if (guestToken == null || guestToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Guest token must not be empty"
            );
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
    }

    private void validateStock(ProductVariant productVariant, int newQuantity) {

        Inventory inventory = inventoryRepository.findByProductVariant_Id(productVariant.getId())
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found for productVariant " + productVariant.getId()));

        if(newQuantity > inventory.getAvailableQuantity()){
            throw new InsufficientStockException("Insufficient stock. Available quantity: " + inventory.getAvailableQuantity());
        }
    }

    private CartItem getCartItem(Cart cart, Long cartItemId) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElse(null);

        if(cartItem == null){
            throw new EntityNotFoundException("Cart item not found " + cartItemId);
        }else if(!cartItem.getCart().getId().equals(cart.getId())){
            throw new IllegalArgumentException("Cart item does not belong to this cart");
        }

        return cartItem;
    }

}
