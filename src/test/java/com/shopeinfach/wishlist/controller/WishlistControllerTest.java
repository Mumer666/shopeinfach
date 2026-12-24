package com.shopeinfach.wishlist.controller;

import com.shopeinfach.wishlist.dto.ProductSummaryResponse;
import com.shopeinfach.wishlist.dto.WishlistItemResponse;
import com.shopeinfach.wishlist.dto.WishlistResponse;
import com.shopeinfach.wishlist.service.WishlistFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(WishlistController.class)
public class WishlistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WishlistFacade wishlistFacade;

    private final Long userId = 1L;
    private final Long productId = 10L;
    private final Long wishlistId = 15L;
    private final Long wishlistItemId = 20L;

    private WishlistResponse wishlistResponse;

    @BeforeEach
    void setUp() {
        ProductSummaryResponse productSummaryResponse = new ProductSummaryResponse(
                productId,
                "iPhone 18",
                new BigDecimal("1500"),
                "www.iphone18.com",
                Boolean.TRUE
        );

        WishlistItemResponse wishlistItemResponse = new WishlistItemResponse(
                wishlistItemId,
                productSummaryResponse,
                LocalDateTime.now()
        );

        wishlistResponse = new WishlistResponse(
                wishlistId,
                List.of(wishlistItemResponse)
        );
    }


    private Authentication authenticatedUser() {
        return new UsernamePasswordAuthenticationToken(userId,null,List.of(new SimpleGrantedAuthority("Role_User")));
    }

    @Test
    public void shouldGetWishlist() throws Exception {
        when(wishlistFacade.createWishlist(userId)).thenReturn(wishlistResponse);
        mockMvc.perform(get("/api/v1/wishlist").with(authentication(authenticatedUser())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishlistId").value(wishlistId))
                .andExpect(jsonPath("$.wishlistItemResponse.length()").value(1))
                .andExpect(jsonPath("$.wishlistItemResponse[0].productSummaryResponse.productId").value(productId));

        verify(wishlistFacade, times(1)).createWishlist(userId);
    }

}
