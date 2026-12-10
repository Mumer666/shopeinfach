package com.shopeinfach.identity.repository;


import com.shopeinfach.identity.entity.User;
import com.shopeinfach.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUserByEmail() {

        User user = new User();

        user.setFirstName("Ali");
        user.setLastName("Khan");
        user.setEmail("ali@example.com");
        user.setPasswordHash("test-hash");

        User savedUser = userRepository.save(user);

        assertThat(savedUser.getId()).isNotNull();

        assertThat(userRepository.existsByEmail("ali@example.com"))
                .isTrue();

        assertThat(userRepository.findByEmail("ali@example.com"))
                .isPresent();
    }
}
