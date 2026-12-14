package com.shopeinfach.cart.repository;

import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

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
}
