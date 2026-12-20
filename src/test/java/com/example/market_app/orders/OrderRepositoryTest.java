package com.example.market_app.orders;

import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.model.OrderItem;
import com.example.market_app.orders.repository.OrderItemRepository;
import com.example.market_app.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class OrderRepositoryTest {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Test
    public void findWithItems_shouldReturnOrderWithItems() {
        var items = itemRepository.findAll();
        var orderItems = orderItemRepository.saveAll(items.stream()
                .map(item -> new OrderItem(null, item, item.getPrice(), item.getCount(), LocalDateTime.now()))
                .toList());
        orderRepository.save(new Order(null, orderItems, 1300L));

        var orders = orderRepository.findAllOrders();
        var optOrder = orderRepository.findWithItems(orders.getFirst().getId());
        var order = optOrder.orElse(null);

        assertNotNull(order);
        assertEquals(2, order.getItems().size());
    }

    @Test
    public void findWithItems_shouldReturnNull() {
        var optOrder = orderRepository.findWithItems(9999L);
        var order = optOrder.orElse(null);

        assertNull(order);
    }
}
