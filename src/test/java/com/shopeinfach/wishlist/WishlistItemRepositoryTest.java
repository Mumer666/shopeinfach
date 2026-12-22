package com.shopeinfach.wishlist;

import com.shopeinfach.catalog.entity.Brand;
import com.shopeinfach.catalog.entity.Category;
import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.repository.BrandRepository;
import com.shopeinfach.catalog.repository.CategoryRepository;
import com.shopeinfach.catalog.repository.ProductRepository;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.wishlist.entity.Wishlist;
import com.shopeinfach.wishlist.entity.WishlistItem;
import com.shopeinfach.wishlist.repository.WishlistItemRepository;
import com.shopeinfach.wishlist.repository.WishlistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class WishlistItemRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private WishlistRepository wishlistRepository;

    private Product createProduct() {

        Category category = categoryRepository.save(new Category("smartphones", "all smartphones belong to this category"));
        Brand brand = brandRepository.save(new Brand("samsung", "all samsung phones belong to this brand"));
        Product product = new Product("SGS25","samsung latest flagship mobile", category, brand);
        return productRepository.save(product);
    }


    public User createUser() {
        User user = new User("umer", "amjad", "mamjad01@gmail.com", "Umer1234");
        user.setEnabled(true);
        return userRepository.save(user);
    }

    public Wishlist createWishlist(User user) {
        Wishlist wishlist = new Wishlist(user);
        return wishlistRepository.save(wishlist);
    }

    @Test
    public void shouldAddWishlistItemInWishlist() {
        User user = createUser();
        Wishlist wishlist = createWishlist(user);
        Product product = createProduct();

        WishlistItem wishlistItem = new WishlistItem(wishlist, product);
        WishlistItem savedWishlistItem = wishlistItemRepository.save(wishlistItem);

        assertThat(savedWishlistItem).isNotNull();
        assertThat(wishlistItemRepository.findById(savedWishlistItem.getId())).isNotNull();
        assertThat(savedWishlistItem.getProduct().getName()).isEqualTo(product.getName());
    }

    @Test
    public void shouldDeleteWishlistItemInWishlist() {
        User user = createUser();
        Wishlist wishlist = createWishlist(user);
        Product product = createProduct();

        WishlistItem wishlistItem = new WishlistItem(wishlist, product);
        WishlistItem savedWishlistItem = wishlistItemRepository.save(wishlistItem);

        wishlistItemRepository.deleteByWishlist_IdAndProduct_Id(savedWishlistItem.getId(), product.getId());

        assertThat(wishlistItemRepository.findByWishlist_IdAndProduct_Id(savedWishlistItem.getId(), product.getId())).isInstanceOf(Optional.class);
    }
}
