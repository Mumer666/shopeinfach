package com.shopeinfach.wishlist;

import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.wishlist.entity.Wishlist;
import com.shopeinfach.wishlist.repository.WishlistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class WishlistRepositoryTest{

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WishlistRepository wishlistRepository;


    public User createUser() {
        User user = new User("umer", "amjad", "mamjad01@gmail.com", "Umer1234");
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Test
    public void shouldCreateWishlist(){
        User user = createUser();
        Wishlist wishlist = wishlistRepository.save(new Wishlist(user));

        assertThat(wishlist).isNotNull();
        assertThat(wishlist.getId()).isNotNull();
        assertThat(wishlist.getUser().getFirstName()).isEqualTo("umer");
    }

    @Test
    public void shouldCheckIfWishlistExistByUserId(){
        User user = createUser();
        Wishlist wishlist = wishlistRepository.save(new Wishlist(user));

        assertThat(wishlist).isNotNull();
        assertThat(wishlist.getId()).isNotNull();
        assertThat(wishlistRepository.findByUser_Id(user.getId())).isPresent();
    }
}
