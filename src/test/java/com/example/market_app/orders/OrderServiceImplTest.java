package com.example.market_app.orders;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.service.ItemService;
import com.example.market_app.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.example.market_app.enums.ActionType.PLUS;
import static com.example.market_app.enums.SortType.ALPHA;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void getAll_shouldReturnZeroOrders() {
        var flow = orderService.getAll();

        StepVerifier
                .create(flow)
                .assertNext(response -> assertEquals(0, response.size()))
                .verifyComplete();
    }

    @Test
    void getAll_shouldReturnTwoOrders() {
        var flow = itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)
                .then(Mono.defer(() -> itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)))
                .then(Mono.defer(() -> itemService.buy("3")))
                .then(Mono.defer(orderService::getAll));

        StepVerifier
                .create(flow)
                .assertNext(response -> {
                    assertEquals(1, response.size());
                    assertEquals(1000, response.getFirst().totalSum());
                })
                .verifyComplete();
    }

    @Test
    void get_shouldReturnOrder() {
        var flow = itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)
                .then(Mono.defer(() -> itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)))
                .then(Mono.defer(() -> itemService.buy("3")))
                .then(Mono.defer(orderService::getAll))
                .flatMap(orders -> orderService.get(orders.getFirst().id(), false));

        StepVerifier
                .create(flow)
                .assertNext(response -> {
                    assertEquals(1000, response.order().totalSum());
                    assertEquals("black umbrella", response.order().items().getFirst().description());
                })
                .verifyComplete();
    }

    @Test
    void get_shouldThrowExceptionIfOrderNotFound() {
        var order = orderService.get(9999L, false);

        StepVerifier
                .create(order)
                .expectErrorMatches(throwable -> throwable instanceof NotFoundException
                        && throwable.getMessage().equals("Requested order was not found"))
                .verify();
    }
}