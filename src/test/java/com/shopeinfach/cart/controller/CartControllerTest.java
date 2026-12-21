package com.shopeinfach.cart.controller;

import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.service.CartService;
import com.shopeinfach.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private UserRepository userRepository;

    private Cart guestCart;

    private static final String GUEST_TOKEN = "guest-token-123";

    @BeforeEach
    public void setUp() {
        guestCart = mock(Cart.class);
        when(guestCart.getId()).thenReturn(1L);
        when(guestCart.getGuestToken()).thenReturn(GUEST_TOKEN);
        when(guestCart.getCartItems()).thenReturn(List.of());
    }

    //------------------------------------------
    //          Create Guest Cart
    //------------------------------------------

    @Test
    public void createGuestCartTest() throws Exception {
        when(cartService.createGuestCart()).thenReturn(guestCart);

        mockMvc.perform(post("/api/v1/cart/guest"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.guestToken").value(GUEST_TOKEN))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalQuantity").value(0))
                .andExpect(jsonPath("$.subTotal").value(0));

        verify(cartService).createGuestCart();
    }


    //------------------------------------------
    //          Get Guest Cart
    //------------------------------------------

    @Test
    public void getGuestCartTest() throws Exception {
        when(cartService.getGuestCart(GUEST_TOKEN)).thenReturn(guestCart);

        mockMvc.perform(get("/api/v1/cart/guest").header("X-Guest-Token", GUEST_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.guestToken").value(GUEST_TOKEN))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalQuantity").value(0))
                .andExpect(jsonPath("$.subTotal").value(0));

        verify(cartService).getGuestCart(GUEST_TOKEN);
    }

    //------------------------------------------
    //          Add Item To Guest Cart
    //------------------------------------------

    @Test
    public void addCartItemsToGuestCartTest() throws Exception {
        when(cartService.getGuestCart(GUEST_TOKEN)).thenReturn(guestCart);

        String requestBody = " {\n" +
                "                    \"variantId\": 10,\n" +
                "                    \"quantity\": 2\n" +
                "                }";
        mockMvc.perform(post("/api/v1/cart/guest/items")
                .header("X-Guest-Token", GUEST_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.guestToken").value(GUEST_TOKEN))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalQuantity").value(0))
                .andExpect(jsonPath("$.subTotal").value(0));
        verify(cartService).addItemToGuestCart(GUEST_TOKEN, 10L, 2);
        verify(cartService).getGuestCart(GUEST_TOKEN);
    }


    // ----------------------------------------
    //    UPDATE GUEST CART ITEM
    // ----------------------------------------

    @Test
    public void updateCartItemQuantityTest() throws Exception {
        when(cartService.getGuestCart(GUEST_TOKEN)).thenReturn(guestCart);

        String requestBody = "{\n" +
                "                \"quantity\": 2\n" +
                "    }";
        mockMvc.perform(put("/api/v1/cart/guest/items/101")
                .header("X-Guest-Token", GUEST_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.guestToken").value(GUEST_TOKEN))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalQuantity").value(0))
                .andExpect(jsonPath("$.subTotal").value(0));
        verify(cartService).updateGuestCartItemQuantity(GUEST_TOKEN, 101L, 2);
        verify(cartService).getGuestCart(GUEST_TOKEN);
    }

    //------------------------------------------
    //     Remove Cart Item From Guest Cart
    //------------------------------------------

    @Test
    public void deleteCartItemTest() throws Exception {
        when(cartService.getGuestCart(GUEST_TOKEN)).thenReturn(guestCart);

        mockMvc.perform(delete("/api/v1/cart/guest/items/101")
                .header("X-Guest-Token", GUEST_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.guestToken").value(GUEST_TOKEN))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalQuantity").value(0))
                .andExpect(jsonPath("$.subTotal").value(0));
        verify(cartService).removeGuestCartItem(GUEST_TOKEN, 101L);
        verify(cartService).getGuestCart(GUEST_TOKEN);
    }

    // =========================
    // VALIDATION
    // =========================

    @Test
    void shouldRejectInvalidQuantityWhenAddingItem() throws Exception {

        String requestBody = """
                {
                    "variantId": 10,
                    "quantity": 0
                }
                """;

        mockMvc.perform(
                        post("/api/v1/cart/guest/items")
                                .header("X-Guest-Token", GUEST_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest());

        verify(cartService, never()).addItemToGuestCart(
                anyString(), anyLong(), anyInt()
        );
    }

    @Test
    void shouldRejectInvalidQuantityWhenUpdatingItem() throws Exception {

        String requestBody = """
                {
                    "quantity": -1
                }
                """;

        mockMvc.perform(
                        put("/api/v1/cart/guest/items/101")
                                .header("X-Guest-Token", GUEST_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest());

        verify(cartService, never()).updateGuestCartItemQuantity(
                anyString(), anyLong(), anyInt()
        );
    }

    @Test
    void shouldReturnValidationErrorWhenQuantityIsZero() throws Exception {

        String requestBody = """
            {
                "variantId": 10,
                "quantity": 0
            }
            """;

        mockMvc.perform(
                        post("/api/v1/cart/guest/items")
                                .header("X-Guest-Token", GUEST_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("request validation failed"))
                .andExpect(jsonPath("$.validationErrors.quantity")
                        .value("Quantity must be greater than zero"))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/cart/guest/items"));

        verify(cartService, never()).addItemToGuestCart(
                anyString(), anyLong(), anyInt()
        );
    }
}
