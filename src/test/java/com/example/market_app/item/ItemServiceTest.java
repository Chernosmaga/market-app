package com.example.market_app.item;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import static com.example.market_app.enums.ActionType.MINUS;
import static com.example.market_app.enums.ActionType.PLUS;
import static com.example.market_app.enums.SortType.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ItemServiceTest {
    private final ItemService itemService;

    @Autowired
    public ItemServiceTest(ItemService itemService) {
        this.itemService = itemService;
    }

    @Test
    public void search_shouldReturnTwoItems() {
        var items = itemService.search("", NO, 1, 5);

        assertEquals(2, items.items().size());
        assertFalse(items.paging().hasNext());
    }

    @Test
    public void search_shouldReturnOneItem() {
        var items = itemService.search("umbr", NO, 1, 5);

        assertEquals(1, items.items().size());
        assertFalse(items.paging().hasNext());
    }

    @Test
    public void search_shouldSortByPrice() {
        var items = itemService.search("", PRICE, 1, 5);

        assertEquals(800, items.items().getFirst().price());
        assertEquals(500, items.items().get(1).price());
    }

    @Test
    public void search_shouldSortByTitle() {
        var items = itemService.search("", ALPHA, 1, 5);

        assertEquals("cap", items.items().getFirst().title());
        assertEquals("umbrella", items.items().get(1).title());
    }

    @Test
    public void get_shouldReturnItemById() {
        var item = itemService.get(1L);

        assertEquals("umbrella", item.title());
        assertNull(item.imgPath());
        assertEquals("black umbrella", item.description());
    }

    @Test
    public void get_shouldThrowExceptionIfItemNotFound() {
        assertThrows(NotFoundException.class, () -> itemService.get(999L));
    }

    @Test
    public void modifyQuantity_shouldIncreaseQuantityForFirstItem() {
        var currentItem = itemService.get(1L);

        assertEquals(5, currentItem.count());

        var items = itemService.modifyQuantity(1L, "umb", ALPHA, 1, 5, PLUS);

        assertEquals(6, items.items().getFirst().count());
    }

    @Test
    @Sql(statements = "update items i set i.count = 5 where i.id = 1")
    public void modifyQuantity_shouldDecreaseQuantityForFirstItem() {
        var currentItem = itemService.get(1L);

        assertEquals(5, currentItem.count());

        var items = itemService.modifyQuantity(1L, "umb", ALPHA, 1, 5, MINUS);

        assertEquals(4, items.items().getFirst().count());
    }
}
