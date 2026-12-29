package com.shopeinfach.order;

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
import com.shopeinfach.order.entity.*;
import com.shopeinfach.order.repository.OrderAddressRepository;
import com.shopeinfach.order.repository.OrderItemRepository;
import com.shopeinfach.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class OrderAddressRepositoryTest {
    @Autowired
    OrderItemRepository orderItemRepository;
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    BrandRepository brandRepository;
    @Autowired
    ProductVariantRepository productVariantRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    OrderAddressRepository orderAddressRepository;

    public User createUser() {
        User user = new User("umer", "amjad", "umer@gmail.com", "1234");
        return userRepository.save(user);
    }

    private Product createProduct() {

        Category category = categoryRepository.save(new Category("smartphones", "all smartphones belong to this category"));
        Brand brand = brandRepository.save(new Brand("samsung", "all samsung phones belong to this brand"));
        Product product = new Product("SGS25","samsung latest flagship mobile", category, brand);
        return productRepository.save(product);
    }

    private List<ProductVariant> addProductVariantOfProduct(Product product) {

        ProductVariant variant1 = new ProductVariant(product, "SGS25-BLK-128", new BigDecimal("999.99"));
        productVariantRepository.save(variant1);
        ProductVariant variant2 = new ProductVariant(product, "SGS25-BLK-256", new BigDecimal("1222.99"));
        productVariantRepository.save(variant2);
        ProductVariant variant3 = new ProductVariant(product, "SGS25-SLV-512", new BigDecimal("1600.99"));
        productVariantRepository.save(variant3);

        return productVariantRepository.findAllByProduct_Id(product.getId());

    }

    private Order createOrder(User user) {
        Order order = new Order(
                "od1212",
                user,
                null,
                "umer@gmail.com",
                OrderStatus.PENDING_PAYMENT,
                new BigDecimal(1600.99),
                new BigDecimal(5.50),
                new BigDecimal(0.00),
                new BigDecimal(1606.49));

        return orderRepository.save(order);
    }


    private OrderItem AddOrderItem(Order order, Product product, ProductVariant productVariant) {

        OrderItem orderItem = new OrderItem(
                productVariant,
                product.getName(),
                productVariant.getSku(),
                null,
                1,
                productVariant.getPrice());
        order.addOrderItem(orderItem);
        return orderItemRepository.save(orderItem);
    }

    @Test
    public void shouldAddDeliveryAddress() {
        User user = createUser();
        Order order = createOrder(user);
        Product product = createProduct();
        List<ProductVariant> productVariants = addProductVariantOfProduct(product);
        OrderItem  orderItem = AddOrderItem(order, product, productVariants.get(0));

        OrderAddress orderAddress = new OrderAddress(
                AddressType.SHIPPING,
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                "Max-Planck-Ring",
                "7",
                null,
                "ilmenau",
                "98693",
                "DE"
        );
        order.addOrderAddress(orderAddress);
        orderAddressRepository.save(orderAddress);

        OrderAddress savedOrderAddress = orderAddressRepository.findByOrder_IdAndAddressType(
                order.getId(), AddressType.SHIPPING).orElse(null);

        assertThat(savedOrderAddress).isNotNull();
        assertThat(savedOrderAddress.getAddressType()).isEqualTo(AddressType.SHIPPING);
        assertThat(savedOrderAddress.getOrder().getOrderItems().getFirst().getProductVariant().getSku()).isEqualTo(productVariants.get(0).getSku());
    }

}
