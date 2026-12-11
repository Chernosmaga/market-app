package com.example.market_app.items;

import com.example.market_app.items.controller.ItemController;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.dto.PaginationResponseDto;
import com.example.market_app.items.service.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.example.market_app.enums.ActionType.MINUS;
import static com.example.market_app.enums.ActionType.PLUS;
import static com.example.market_app.enums.SortType.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
public class ItemControllerTest {
    @MockitoBean
    private ItemService itemService;
    @Autowired
    private MockMvc mockMvc;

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
        var data = new ArrayList<ItemResponseDto>();
        data.add(cap);
        data.add(umbrella);
        var items = new ArrayList<List<ItemResponseDto>>();
        items.add(data);
        var paging = new PaginationResponseDto(1, 1, false, false);
        var sortedItemsByPrice = data.stream()
                .sorted(Comparator.comparing(ItemResponseDto::price, Comparator.naturalOrder())).toList();

        when(itemService.search("test", NO, 1, 5))
                .thenReturn(new ItemPaginationResponseDto(List.of(List.of()), "test", NO, paging));
        when(itemService.search("", NO, 1, 5))
                .thenReturn(new ItemPaginationResponseDto(items, "", NO, paging));
        when(itemService.search("", ALPHA, 1, 5))
                .thenReturn(new ItemPaginationResponseDto(items, "", ALPHA, paging));
        when(itemService.search("", PRICE, 1, 5))
                .thenReturn(new ItemPaginationResponseDto(List.of(sortedItemsByPrice), "", PRICE, paging));

        when(itemService.modifyQuantity("1", 1L, "", NO, 1, 5, PLUS))
                .thenReturn(new ItemPaginationResponseDto(items, "", NO, paging));

        when(itemService.get(1L)).thenReturn(umbrella);
    }

    @Test
    public void search_shouldReturnNoItems() throws Exception {
        mockMvc.perform(get("/items")
                .param("search", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("search"))
                .andExpect(model().attributeExists("sort"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    if (!items.isEmpty()) {
                        for (Object row : items) {
                            assertInstanceOf(List.class, row);
                            List<?> rowList = (List<?>) row;
                            assertTrue(rowList.isEmpty());
                        }
                    }
                });
    }

    @Test
    public void search_shouldReturnTwoItems() throws Exception {
        mockMvc.perform(get("/items")
                .param("search", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("search"))
                .andExpect(model().attributeExists("sort"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    if (!items.isEmpty()) {
                        List<?> rowList = (List<?>) items.getFirst();
                        assertInstanceOf(List.class, rowList);
                        assertEquals(2, rowList.size());
                    }
                });
    }

    @Test
    public void search_shouldReturnTwoItemsSortedByTitleAsc() throws Exception {
        mockMvc.perform(get("/items")
                        .param("search", "")
                        .param("sort", "ALPHA"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("search"))
                .andExpect(model().attributeExists("sort"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    if (!items.isEmpty()) {
                        List<?> rowList = (List<?>) items.getFirst();
                        assertInstanceOf(List.class, rowList);
                        assertEquals(2, rowList.size());

                        assertInstanceOf(ItemResponseDto.class, rowList.getFirst());
                        assertInstanceOf(ItemResponseDto.class, rowList.get(1));

                        ItemResponseDto cap = (ItemResponseDto) rowList.getFirst();
                        assertEquals("cap", cap.title());
                        ItemResponseDto umbrella = (ItemResponseDto) rowList.get(1);
                        assertEquals("umbrella", umbrella.title());
                    }
                });
    }

    @Test
    public void search_shouldReturnTwoItemsSortedByPriceDesc() throws Exception {
        mockMvc.perform(get("/items")
                        .param("search", "")
                        .param("sort", "PRICE"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("search"))
                .andExpect(model().attributeExists("sort"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    List<?> items = (List<?>) modelAndView.getModel().get("items");

                    assertNotNull(items);
                    if (!items.isEmpty()) {
                        List<?> rowList = (List<?>) items.getFirst();
                        assertInstanceOf(List.class, rowList);
                        assertEquals(2, rowList.size());

                        assertInstanceOf(ItemResponseDto.class, rowList.getFirst());
                        assertInstanceOf(ItemResponseDto.class, rowList.get(1));

                        ItemResponseDto cap = (ItemResponseDto) rowList.getFirst();
                        assertEquals(500L, cap.price());
                        ItemResponseDto umbrella = (ItemResponseDto) rowList.get(1);
                        assertEquals(800L, umbrella.price());
                    }
                });
    }

    @Test
    public void modifyQuantity_shouldIncreaseItemByOneInCart() throws Exception {
        mockMvc.perform(post("/items/{id}", 1L)
                        .param("action", "PLUS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items?search=&sort=NO&pageNumber=1&pageSize=5"));

        verify(itemService).modifyQuantity("2", 1L, "", NO, 1, 5, PLUS);
    }

    @Test
    public void modifyQuantity_shouldDecreaseItemByOneInCart() throws Exception {
        mockMvc.perform(post("/items/{id}", 1L)
                        .param("action", "MINUS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items?search=&sort=NO&pageNumber=1&pageSize=5"));

        verify(itemService).modifyQuantity("1", 1L, "", NO, 1, 5, MINUS);
    }

    @Test
    public void get_shouldReturnItem() throws Exception {
        mockMvc.perform(get("/items/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(view().name("item"))
                .andExpect(result -> {
                    ModelAndView modelAndView = result.getModelAndView();
                    ItemResponseDto item = (ItemResponseDto) modelAndView.getModel().get("item");

                    assertEquals(5, item.count());
                });
    }
}
