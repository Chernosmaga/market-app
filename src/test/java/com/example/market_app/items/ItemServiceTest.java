package com.example.market_app.items;

import com.example.market_app.exception.DataViolationException;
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

        assertEquals(2, items.items().getFirst().size());
        assertFalse(items.paging().hasNext());
    }

    @Test
    public void search_shouldReturnOneItem() {
        var items = itemService.search("umbr", NO, 1, 5);

        assertEquals(1, items.items().getFirst().size());
        assertFalse(items.paging().hasNext());
    }

    @Test
    public void search_shouldSortByPrice() {
        var response = itemService.search("", PRICE, 1, 5);
        var items = response.items().getFirst();

        assertEquals(800, items.getFirst().price());
        assertEquals(500, items.get(1).price());
    }

    @Test
    public void search_shouldSortByTitle() {
        var response = itemService.search("", ALPHA, 1, 5);
        var items = response.items().getFirst();

        assertEquals("cap", items.getFirst().title());
        assertEquals("umbrella", items.get(1).title());
    }

    @Test
    public void get_shouldReturnItemById() {
        var item = itemService.get(2L);

        assertEquals("cap", item.title());
        assertNull(item.imgPath());
        assertEquals("white cap", item.description());
    }

    @Test
    public void get_shouldThrowExceptionIfItemNotFound() {
        assertThrows(NotFoundException.class, () -> itemService.get(999L));
    }

    @Test
    @Sql(statements = "update items i set i.count = 5 where i.id = 1")
    public void modifyQuantity_shouldDecreaseQuantityForFirstItem() {
        var currentItem = itemService.get(1L);

        assertEquals(5, currentItem.count());

        var response =
                itemService.modifyQuantity("1", 1L, "umb", ALPHA, 1, 5, PLUS);
        System.out.println(response);
        var items = response.items().getFirst();

        assertEquals(4, items.getFirst().count());
    }

    @Test
    @Sql(statements = "update items i set i.count = 5 where i.id = 1")
    public void modifyQuantity_shouldIncreaseQuantityForFirstItem() {
        var currentItem = itemService.get(1L);

        assertEquals(5, currentItem.count());

        var response =
                itemService.modifyQuantity("1", 1L, "umb", ALPHA, 1, 5, MINUS);
        var items = response.items().getFirst();

        assertEquals(6, items.getFirst().count());
    }

    @Test
    public void getItemsInCart_shouldReturnZeroItemsInCart() {
        var response = itemService.getItemsInCart("1");

        assertTrue(response.items().isEmpty());
        assertEquals(0, response.total());
    }

    @Test
    public void getItemsInCart_shouldReturnTwoItemsInCart() {
        itemService.modifyQuantity("2", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.modifyQuantity("2", 2L, "cap", ALPHA, 1, 5, PLUS);
        var cart = itemService.getItemsInCart("2");

        assertEquals(2, cart.items().size());
        assertEquals(1300, cart.total());
    }

    @Test
    @Sql(statements = "update items i set i.count = 5 where i.id = 1")
    public void modifyItemsQuantityInCart_shouldIncreaseItemsInCartByOne() {
        var response = itemService.modifyItemsQuantityInCart("4", 1L, PLUS);
        var items = itemService.search("umbrella", ALPHA, 1, 5);

        assertEquals(4, items.items().getFirst().getFirst().count());
        assertEquals(500, response.total());
        assertEquals(1, response.items().size());
    }

    @Test
    @Sql(statements = "update items i set i.count = 5 where i.id = 1")
    public void modifyItemsQuantityInCart_shouldDecreaseItemsInCartByTwo() {
        itemService.modifyQuantity("1", 1L, "umb", ALPHA, 1, 5, PLUS);
        var response = itemService.modifyItemsQuantityInCart("1", 1L, PLUS);
        var items = itemService.search("umbrella", ALPHA, 1, 5);

        assertEquals(3, items.items().getFirst().getFirst().count());
        assertEquals(1000, response.total());
        assertEquals(2, response.items().size());
    }

    @Test
    public void buy_shouldCreateOrderAndDeleteItemsInCart() {
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS);
        var cart = itemService.getItemsInCart("3");

        assertEquals(2, cart.items().size());
        assertEquals(1000, cart.total());

        itemService.buy("3");
        var updatedCart = itemService.getItemsInCart("3");

        assertEquals(0, updatedCart.items().size());
        assertEquals(0, updatedCart.total());
    }

    @Test
    public void buy_shouldThrowExceptionIfCartIsEmpty() {
        assertThrows(DataViolationException.class, () -> itemService.buy("3"));
    }
}
