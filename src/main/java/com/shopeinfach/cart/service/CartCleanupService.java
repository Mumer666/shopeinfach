package com.shopeinfach.cart.service;

import com.shopeinfach.cart.repository.CartRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CartCleanupService {

    private static final Logger log = LoggerFactory.getLogger(CartCleanupService.class);
    private final CartRepository cartRepository;

    public CartCleanupService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Scheduled(
            cron = "${shopeinfach.cart.cleanup.cron:0 0 3 * * *}",
            zone = "UTC"
    )
    @Transactional
    public void cleanupExpiredGuestCarts() {
        int deleteCount = cartRepository.deleteExpiredGuestCarts(LocalDateTime.now());
        log.info("Deleted {} expired guest carts", deleteCount);

    }
}
