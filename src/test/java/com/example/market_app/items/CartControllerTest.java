package com.example.market_app.items;

import com.example.market_app.items.controller.CartController;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.service.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;

import static com.example.market_app.enums.ActionType.MINUS;
import static com.example.market_app.enums.ActionType.PLUS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
public class CartControllerTest {
    @MockitoBean
    private ItemService itemService;
    @Autowired
    private MockMvc mockMvc;
    private MockHttpSession session;
    private CartResponseDto cart;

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
        var items = new ArrayList<ItemResponseDto>();
        items.add(umbrella);
        items.add(cap);
        cart = new CartResponseDto(items, 1300L);
        session = new MockHttpSession();
    }

    @Test
    public void getItemsInCart_shouldReturnNoItems() throws Exception {
        when(itemService.getItemsInCart(session.getId())).thenReturn(new CartResponseDto(List.of(), 0L));

        mockMvc.perform(get("/cart/items").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("total"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    assertEquals(0, items.size());
                    assertEquals(0L, modelAndView.getModel().get("total"));
                });
    }

    @Test
    public void getItemsInCart_shouldReturnTwoItems() throws Exception {
        when(itemService.getItemsInCart(session.getId())).thenReturn(cart);

        mockMvc.perform(get("/cart/items").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("total"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    assertEquals(2, items.size());
                    assertEquals(1300L, modelAndView.getModel().get("total"));
                });
    }

    @Test
    public void modifyItemsQuantityInCart_shouldIncreaseFirstItemByOne() throws Exception {
        when(itemService.modifyItemsQuantityInCart(session.getId(), 1L, PLUS)).thenReturn(cart);

        mockMvc.perform(post("/cart/items")
                        .param("id", "1")
                        .param("action", "PLUS")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("total"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> resultItems = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(resultItems);
                    assertEquals(2, resultItems.size());
                    assertEquals(1300L, modelAndView.getModel().get("total"));

                    ItemResponseDto item = (ItemResponseDto) resultItems.getFirst();
                    assertEquals(5, item.count());
                });

        verify(itemService).modifyItemsQuantityInCart(eq(session.getId()), eq(1L), eq(PLUS));
    }

    @Test
    public void modifyItemsQuantityInCart_shouldDecreaseFirstItemByOne() throws Exception {
        when(itemService.modifyItemsQuantityInCart(session.getId(), 1L, MINUS)).thenReturn(cart);

        mockMvc.perform(post("/cart/items")
                        .param("id", "1")
                        .param("action", "MINUS")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("total"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    assertEquals(2, items.size());
                    assertEquals(1300L, modelAndView.getModel().get("total"));

                    ItemResponseDto item = (ItemResponseDto) items.getFirst();
                    assertEquals(5, item.count());
                });

        verify(itemService).modifyItemsQuantityInCart(eq(session.getId()), eq(1L), eq(MINUS));
    }

    @Test
    public void processPayment_shouldRedirectToOrdersTemplate() throws Exception {
        mockMvc.perform(post("/buy").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/0?newOrder=true"));
    }
}
