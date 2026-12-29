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
import com.shopeinfach.order.entity.Order;
import com.shopeinfach.order.entity.OrderItem;
import com.shopeinfach.order.entity.OrderStatus;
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
@AutoConfigureTestDatabase( replace = AutoConfigureTestDatabase.Replace.NONE )
public class OrderItemRepositoryTest {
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

    @Test
    public void shouldAddOrderItem() {
        User user = createUser();
        Product product = createProduct();
        Order order = createOrder(user);
        List<ProductVariant> productVariants = addProductVariantOfProduct(product);


        OrderItem orderItem = new OrderItem(
                productVariants.getFirst(),
                product.getName(),
                productVariants.getFirst().getSku(),
                null,
                1,
                productVariants.getFirst().getPrice());
        order.addOrderItem(orderItem);
        OrderItem savedOrderItem = orderItemRepository.save(orderItem);


        List<OrderItem> userOderItems = orderItemRepository.findByOrder_Id(order.getId());
        assertThat(userOderItems.size()).isEqualTo(1);
        assertThat(userOderItems.getFirst().getProductVariant().getProduct().getName()).isEqualTo(product.getName());
    }

    @Test
    public void shouldAddMultipleOrderItems() {
        User user = createUser();
        Product product = createProduct();
        Order order = createOrder(user);
        List<ProductVariant> productVariants = addProductVariantOfProduct(product);

        OrderItem orderItem = new OrderItem(
                productVariants.get(0),
                product.getName(),
                productVariants.get(0).getSku(),
                null,
                1,
                productVariants.get(0).getPrice());
        order.addOrderItem(orderItem);
        orderItemRepository.save(orderItem);

        OrderItem orderItem1 = new OrderItem(
                productVariants.get(1),
                product.getName(),
                productVariants.get(1).getSku(),
                null,
                1,
                productVariants.get(1).getPrice());
        order.addOrderItem(orderItem1);
        orderItemRepository.save(orderItem1);

        List<OrderItem> userOderItems = orderItemRepository.findByOrder_Id(order.getId());
        assertThat(userOderItems.size()).isEqualTo(2);
        assertThat(userOderItems.get(0).getProductVariant().getProduct().getName()).isEqualTo(product.getName());

        Long oderItemCount = orderItemRepository.countByOrder_Id(order.getId());
        assertThat(oderItemCount).isEqualTo(2);
    }
}
