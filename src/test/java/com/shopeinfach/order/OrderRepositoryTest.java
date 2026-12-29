package com.shopeinfach.order;

import com.shopeinfach.identity.entity.User;
import com.shopeinfach.identity.repository.UserRepository;
import com.shopeinfach.order.entity.Order;
import com.shopeinfach.order.entity.OrderStatus;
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
public class OrderRepositoryTest {

    @Autowired
    UserRepository userRepository;
    @Autowired
    OrderRepository orderRepository;

    private final String orderNumber = "od1212";

    public User createUser() {
        User user = new User("umer", "amjad", "umer@gmail.com", "1234");
        return userRepository.save(user);
    }

    @Test
    public void shouldCreateOrder() {
        User user = createUser();
        Order order = new Order(
                orderNumber,
                user,
                null,
                "umer@gmail.com",
                OrderStatus.PENDING_PAYMENT,
                new BigDecimal(20.00),
                new BigDecimal(5.50),
                new BigDecimal(2.00),
                new BigDecimal(23.50));

        Order savedOrder = orderRepository.save(order);

        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getOrderNumber()).isEqualTo(orderNumber);
        assertThat(savedOrder.getUser().getFirstName()).isEqualTo("umer");
    }

    @Test
    public void shouldReturnTheOrdersOfAUser() {
        User user = createUser();
        Order order = new Order(
                orderNumber,
                user,
                null,
                "umer@gmail.com",
                OrderStatus.PENDING_PAYMENT,
                new BigDecimal(20.00),
                new BigDecimal(5.50),
                new BigDecimal(2.00),
                new BigDecimal(23.50));

        Order order1 = new Order(
                "od1313",
                user,
                null,
                "umer@gmail.com",
                OrderStatus.CONFIRMED,
                new BigDecimal(12.00),
                new BigDecimal(3.50),
                new BigDecimal(0.00),
                new BigDecimal(15.50));

        orderRepository.save(order);
        orderRepository.save(order1);

        List<Order> orders = orderRepository.findByUser_Id(user.getId());

        assertThat(orders.size()).isEqualTo(2);
        assertThat(orders.get(0).getOrderNumber()).isEqualTo(order.getOrderNumber());
        assertThat(orders.get(1).getOrderNumber()).isEqualTo(order1.getOrderNumber());

        List<Order> confirmedOrders = orderRepository.findByStatus(OrderStatus.CONFIRMED);
        assertThat(confirmedOrders.size()).isEqualTo(1);
        assertThat(confirmedOrders.get(0).getOrderNumber()).isEqualTo(order1.getOrderNumber());

    }
}
