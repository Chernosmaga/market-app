package com.example.market_app.orders;

import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.orders.controller.OrderController;
import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {
    @MockitoBean
    private OrderService orderService;
    private final MockMvc mockMvc;

    public OrderControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @BeforeEach
    public void beforeEach() {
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

        when(orderService.getAll()).thenReturn(List.of(order));
        when(orderService.get(1L, false)).thenReturn(orderResponse);
    }

    @Test
    public void getAll_shouldReturnNoOrders() throws Exception {
        when(orderService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> orders = (List<?>) modelAndView.getModel().get("orders");

                    assertNotNull(orders);
                    assertEquals(0, orders.size());
                });
    }

    @Test
    public void getAll_shouldReturnOneOrderWithTwoItems() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> orders = (List<?>) modelAndView.getModel().get("orders");

                    assertNotNull(orders);
                    assertEquals(1, orders.size());

                    OrderResponseDto order = (OrderResponseDto) orders.getFirst();
                    List<?> items = order.items();

                    assertEquals(2, items.size());
                });
    }

    @Test
    public void get_shouldReturnOrder() throws Exception {
        mockMvc.perform(get("/orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(view().name("order"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    OrderResponseDto response = (OrderResponseDto) modelAndView.getModel().get("order");

                    assertNotNull(response);

                    List<?> items = response.items();

                    assertEquals(2, items.size());
                });
    }
}
