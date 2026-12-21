package com.shopeinfach.cart.repository;

import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CartRepositoryTest {
    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void createCart() {
        User user = new User();
        user.setFirstName("first");
        user.setLastName("last");
        user.setEmail("email");
        user.setPasswordHash("password");
        Cart cart = new Cart(userRepository.save(user));
        Cart savedCart = cartRepository.save(cart);

        assertThat(savedCart).isNotNull();
        assertThat(savedCart.getUser().getFirstName()).isEqualTo(user.getFirstName());
    }

    @Test
    void shouldDeleteOnlyExpiredGuestCarts() {

        LocalDateTime now = LocalDateTime.now();

        Cart expiredCart = new Cart("expired-token");
        expiredCart.setExpiryDate(now.minusDays(1));

        Cart validCart = new Cart("valid-token");
        validCart.setExpiryDate(now.plusDays(10));

        Cart legacyCart = new Cart("legacy-token");
        // No expiration date

        cartRepository.save(expiredCart);
        cartRepository.save(validCart);
        cartRepository.save(legacyCart);

        cartRepository.flush();

        int deletedCount =
                cartRepository.deleteExpiredGuestCarts(now);

        assertThat(deletedCount).isEqualTo(1);

        assertThat(cartRepository.findById(expiredCart.getId()))
                .isEmpty();

        assertThat(cartRepository.findById(validCart.getId()))
                .isPresent();

        assertThat(cartRepository.findById(legacyCart.getId()))
                .isPresent();
    }
}
