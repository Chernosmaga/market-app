package com.example.market_app.orders;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.service.ItemService;
import com.example.market_app.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;

import static com.example.market_app.enums.ActionType.PLUS;
import static com.example.market_app.enums.SortType.ALPHA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderServiceImplTest {
    private final OrderService orderService;
    private final ItemService itemService;

    @Autowired
    public OrderServiceImplTest(OrderService orderService, ItemService itemService) {
        this.orderService = orderService;
        this.itemService = itemService;
    }

    @Test
    @Sql(statements = "delete from orders")
    void getAll_shouldReturnZeroOrders() {
        var orders = orderService.getAll();

        assertEquals(0, orders.size());
    }

    @Test
    void getAll_shouldReturnTwoOrders() {
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.buy("3");
        var orders = orderService.getAll();

        assertEquals(1, orders.size());
        assertEquals(1000, orders.getFirst().totalSum());
    }

    @Test
    void get_shouldReturnOrder() {
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.buy("3");
        var orders = orderService.getAll();
        var orderId = orders.getFirst().id();
        var returned = orderService.get(orderId, false);

        assertEquals(1000, returned.order().totalSum());
        assertEquals("black umbrella", returned.order().items().getFirst().description());
    }

    @Test
    void get_shouldThrowExceptionIfOrderNotFound() {
        assertThrows(NotFoundException.class, () -> orderService.get(9999L, false));
    }
}