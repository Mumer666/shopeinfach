package com.shopeinfach.cart.repository;

import com.shopeinfach.cart.entity.Cart;
import com.shopeinfach.cart.entity.CartItem;
import com.shopeinfach.catalog.entity.Brand;
import com.shopeinfach.catalog.entity.Category;
import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.repository.BrandRepository;
import com.shopeinfach.catalog.repository.CategoryRepository;
import com.shopeinfach.catalog.repository.ProductRepository;
import com.shopeinfach.catalog.repository.ProductVariantRepository;
import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CartItemRepositoryTest {

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    BrandRepository brandRepository;

    @Autowired
    ProductVariantRepository productVariantRepository;

    private Product createProduct() {

        Category category = categoryRepository.save(new Category("smartphones", "all smartphones belong to this category"));
        Brand brand = brandRepository.save(new Brand("samsung", "all samsung phones belong to this brand"));
        Product product = new Product("SGS25","samsung latest flagship mobile", category, brand);
        return productRepository.save(product);
    }

    private void addProductVariantOfProduct(Product product) {

        ProductVariant variant1 = new ProductVariant(product, "SGS25-BLK-128", new BigDecimal("999.99"));
        productVariantRepository.save(variant1);
        ProductVariant variant2 = new ProductVariant(product, "SGS25-BLK-256", new BigDecimal("1222.99"));
        productVariantRepository.save(variant2);
        ProductVariant variant3 = new ProductVariant(product, "SGS25-SLV-512", new BigDecimal("1600.99"));
        productVariantRepository.save(variant3);

    }

    public User createUser(){
        User user = new User();
        user.setFirstName("first");
        user.setLastName("last");
        user.setEmail("email");
        user.setPasswordHash("password");
        return userRepository.save(user);
    }

    public Cart createCart(User user){
        Cart  cart = new Cart(user);
        return cartRepository.save(cart);
    }

    @Test
    public void addItemToCart(){
        User user = createUser();
        Cart cart = createCart(user);

        Product product = createProduct();
        addProductVariantOfProduct(product);

        List<ProductVariant> productVariants = productVariantRepository.findAllByProduct_Id(product.getId());

        CartItem cartItem = new CartItem(cart, productVariants.getFirst(), 3);
        CartItem savedCart = cartItemRepository.save(cartItem);

        assertThat(savedCart).isNotNull();
        assertThat(savedCart.getCart().getUser().getFirstName()).isEqualTo(user.getFirstName());
        assertThat(savedCart.getProductVariant().getSku()).isEqualTo(productVariants.getFirst().getSku());


        List<CartItem> cartItems = cartItemRepository.findCartItemsByCart_Id(cart.getId());
        assertThat(cartItems).isNotNull();
        assertThat(cartItems.size()).isEqualTo(1);
        assertThat(cartItems.getFirst().getProductVariant().getSku()).isEqualTo(productVariants.getFirst().getSku());
    }
}
