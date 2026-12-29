package com.example.market_app.orders;

import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.handler.OrderHandler;
import com.example.market_app.orders.service.OrderService;
import com.example.market_app.utils.UtilService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.RenderingResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderHandlerTest {
    @Mock
    private OrderService orderService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private FileRepository fileRepository;

    private OrderHandler orderHandler;

    @BeforeEach
    public void beforeEach() {
        var utilService = new UtilService(itemRepository, fileRepository);
        orderHandler = new OrderHandler(orderService, utilService);

        var umbrella = new ItemResponseDto(
                1L,
                "umbrella",
                "black umbrella",
                null,
                500L,
                5);
        var cap = new ItemResponseDto(
                2L,
                "cap",
                "white cap",
                null,
                800L,
                3);
        var order = new OrderResponseDto(1L, List.of(cap, umbrella), 1300L);
        var orderResponse = new OrderDataResponseDto(order, false);

        lenient().when(orderService.getAll()).thenReturn(Mono.just(List.of(order)));
        lenient().when(orderService.get(1L, false)).thenReturn(Mono.just(orderResponse));
    }

    @Test
    public void getAll_shouldReturnNoOrders() {
        when(orderService.getAll()).thenReturn(Mono.empty());

        var request = MockServerRequest.builder().build();

        StepVerifier.create(orderHandler.getAll(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("orders", rendering.name());

                    List<?> orders = (List<?>) rendering.model().get("orders");
                    assertNotNull(orders);
                    assertEquals(0, orders.size());
                })
                .verifyComplete();
    }

    @Test
    public void getAll_shouldReturnOneOrderWithTwoItems() {
        var request = MockServerRequest.builder().build();

        StepVerifier.create(orderHandler.getAll(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("orders", rendering.name());

                    List<?> orders = (List<?>) rendering.model().get("orders");
                    assertNotNull(orders);
                    assertEquals(1, orders.size());

                    OrderResponseDto order = assertInstanceOf(OrderResponseDto.class, orders.getFirst());
                    assertEquals(2, order.items().size());
                })
                .verifyComplete();
    }

    @Test
    public void get_shouldReturnOrder() {
        var request = MockServerRequest.builder()
                .queryParam("id", "1")
                .build();

        StepVerifier.create(orderHandler.get(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("order", rendering.name());

                    OrderResponseDto responseOrder = assertInstanceOf(
                            OrderResponseDto.class,
                            rendering.model().get("order")
                    );
                    assertNotNull(responseOrder);
                    assertEquals(2, responseOrder.items().size());
                })
                .verifyComplete();
    }
}

