package com.shopeinfach.cart.service;

import com.shopeinfach.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartCleanupServiceTest {

    @InjectMocks
    private CartCleanupService cartCleanupService;

    @Mock
    private CartRepository cartRepository;

    @Test
    void shouldDeleteExpiredGuestCarts() {

        when(cartRepository.deleteExpiredGuestCarts(
                any(LocalDateTime.class)
        )).thenReturn(3);

        cartCleanupService.cleanupExpiredGuestCarts();

        verify(cartRepository, times(1))
                .deleteExpiredGuestCarts(
                        any(LocalDateTime.class)
                );
    }

    @Test
    void shouldHandleNoExpiredGuestCarts() {

        when(cartRepository.deleteExpiredGuestCarts(
                any(LocalDateTime.class)
        )).thenReturn(0);

        cartCleanupService.cleanupExpiredGuestCarts();

        verify(cartRepository, times(1))
                .deleteExpiredGuestCarts(
                        any(LocalDateTime.class)
                );
    }
}
