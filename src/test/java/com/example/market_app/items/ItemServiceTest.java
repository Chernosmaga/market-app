package com.example.market_app.items;

import com.example.market_app.exception.DataViolationException;
import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.example.market_app.enums.ActionType.*;
import static com.example.market_app.enums.SortType.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class ItemServiceTest {
    private final ItemService itemService;

    @Autowired
    public ItemServiceTest(ItemService itemService) {
        this.itemService = itemService;
    }

    @Test
    public void search_shouldReturnTwoItems() {
        var items = itemService.search("", NO, 1, 5);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    assertEquals(2, response.items().getFirst().size());
                    assertFalse(response.paging().hasNext());
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldReturnOneItem() {
        var items = itemService.search("umbr", NO, 1, 5);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    assertEquals(1, response.items().getFirst().size());
                    assertFalse(response.paging().hasNext());
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldSortByPrice() {
        var items = itemService.search("", PRICE, 1, 5);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    var itemsList = response.items().getFirst();

                    assertEquals(800, itemsList.getFirst().price());
                    assertEquals(500, itemsList.get(1).price());
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldSortByTitle() {
        var items = itemService.search("", ALPHA, 1, 5);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    var itemsList = response.items().getFirst();

                    assertEquals("cap", itemsList.getFirst().title());
                    assertEquals("umbrella", itemsList.get(1).title());
                })
                .verifyComplete();
    }

    @Test
    public void get_shouldReturnItemById() {
        var item = itemService.get(2L);

        StepVerifier
                .create(item)
                .assertNext(response -> {
                    assertEquals("cap", response.title());
                    assertNull(response.imgPath());
                    assertEquals("white cap", response.description());
                })
                .verifyComplete();
    }

    @Test
    public void get_shouldThrowExceptionIfItemNotFound() {
        var item = itemService.get(999L);

        StepVerifier
                .create(item)
                .expectErrorMatches(throwable -> throwable instanceof NotFoundException
                        && throwable.getMessage().equals("Requested item was not found"))
                .verify();
    }

    @Test
    public void modifyQuantity_shouldIncreaseQuantityForFirstItemInCart() {
        var currentItem = itemService.get(1L);

        StepVerifier
                .create(currentItem)
                .assertNext(response -> {
                    assertEquals("umbrella", response.title());
                    assertEquals(5, response.count());
                    assertEquals("black umbrella", response.description());
                })
                .verifyComplete();

        var items =
                itemService.modifyQuantity("1", 1L, "umb", ALPHA, 1, 5, PLUS);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    var itemsList = response.items().getFirst();

                    assertEquals(4, itemsList.getFirst().count());
                })
                .verifyComplete();
    }

    @Test
    public void modifyQuantity_shouldDoNothingBecauseNoItemsInCart() {
        var currentItem = itemService.get(1L);

        StepVerifier
                .create(currentItem)
                .assertNext(response -> {
                    assertEquals("umbrella", response.title());
                    assertEquals(5, response.count());
                    assertEquals("black umbrella", response.description());
                })
                .verifyComplete();

        var items =
                itemService.modifyQuantity("1", 1L, "umb", ALPHA, 1, 5, MINUS);

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    var itemsList = response.items().getFirst();

                    assertEquals(5, itemsList.getFirst().count());
                })
                .verifyComplete();
    }

    @Test
    public void modifyQuantity_shouldDeleteAllItemsInCart() {
        var firstFlow =
                itemService.modifyQuantity("2", 1L, "umb", ALPHA, 1, 5, PLUS)
                        .then(Mono.defer(() -> itemService.modifyQuantity("2", 2L, "cap", ALPHA, 1, 5, PLUS)))
                        .then(Mono.defer(() -> itemService.getItemsInCart("2")));

        StepVerifier
                .create(firstFlow)
                .assertNext(cart -> {
                    assertEquals(2, cart.items().size());
                    assertEquals(1300, cart.total());
                })
                .verifyComplete();

        var secondFlow =
                itemService.modifyQuantity("2", 1L, "umb", ALPHA, 1, 5, DELETE)
                        .then(Mono.defer(() -> itemService.modifyQuantity("2", 2L, "cap", ALPHA, 1, 5, DELETE)))
                        .then(Mono.defer(() -> itemService.getItemsInCart("2")));

        StepVerifier
                .create(secondFlow)
                .assertNext(updatedCart -> {
                    assertEquals(0, updatedCart.items().size());
                    assertEquals(0, updatedCart.total());
                })
                .verifyComplete();
    }

    @Test
    public void getItemsInCart_shouldReturnZeroItemsInCart() {
        var cart = itemService.getItemsInCart("1");

        StepVerifier
                .create(cart)
                .assertNext(response -> {
                    assertTrue(response.items().isEmpty());
                    assertEquals(0, response.total());
                })
                .verifyComplete();
    }

    @Test
    public void getItemsInCart_shouldReturnTwoItemsInCart() {
        var flow =
                itemService.modifyQuantity("2", 1L, "umb", ALPHA, 1, 5, PLUS)
                        .then(Mono.defer(() -> itemService.modifyQuantity("2", 2L, "cap", ALPHA, 1, 5, PLUS)))
                        .then(Mono.defer(() -> itemService.getItemsInCart("2")));

        StepVerifier
                .create(flow)
                .assertNext(response -> {
                    assertEquals(2, response.items().size());
                    assertEquals(1300, response.total());
                })
                .verifyComplete();
    }

    @Test
    public void modifyItemsQuantityInCart_shouldDeleteAllItemsInCart() {
        var firstFlow = itemService.modifyItemsQuantityInCart("2", 1L, PLUS)
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("2", 2L, PLUS)))
                .then(Mono.defer(() -> itemService.getItemsInCart("2")));

        StepVerifier
                .create(firstFlow)
                .assertNext(response -> {
                    assertEquals(2, response.items().size());
                    assertEquals(1300, response.total());
                })
                .verifyComplete();

        var secondFlow = itemService.modifyItemsQuantityInCart("2", 1L, DELETE)
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("2", 2L, DELETE)))
                .then(Mono.defer(() -> itemService.getItemsInCart("2")));

        StepVerifier
                .create(secondFlow)
                .assertNext(updatedCart -> {
                    assertEquals(0, updatedCart.items().size());
                    assertEquals(0, updatedCart.total());
                })
                .verifyComplete();
    }

    @Test
    public void modifyItemsQuantityInCart_shouldIncreaseItemsInCartByOne() {
        var items = itemService.modifyItemsQuantityInCart("4", 1L, PLUS)
                .then(Mono.defer(() -> itemService.search("umbrella", ALPHA, 1, 5)));

        StepVerifier
                .create(items)
                .assertNext(response -> {
                    assertEquals(4, response.items().getFirst().getFirst().count());
                    assertEquals(1, response.items().size());
                })
                .verifyComplete();
    }

    @Test
    public void modifyItemsQuantityInCart_shouldDecreaseItemsInCartByTwo() {
        var flow = itemService.modifyItemsQuantityInCart("1", 1L, PLUS)
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("1", 1L, PLUS)))
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("1", 1L, PLUS)))
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("1", 1L, MINUS)))
                .then(Mono.defer(() -> itemService.modifyItemsQuantityInCart("1", 1L, MINUS)))
                .then(Mono.defer(() -> itemService.search("umbrella", ALPHA, 1, 5)));

        StepVerifier
                .create(flow)
                .assertNext(response -> {
                    assertEquals(4, response.items().getFirst().getFirst().count());
                    assertEquals(1, response.items().size());
                })
                .verifyComplete();
    }

    @Test
    public void buy_shouldCreateOrderAndDeleteItemsInCart() {
        var firstFlow = itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)
                .then(Mono.defer(() -> itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, PLUS)))
                .then(Mono.defer(() -> itemService.getItemsInCart("3")));

        StepVerifier
                .create(firstFlow)
                .assertNext(response -> {
                    assertEquals(1, response.items().size());
                    assertEquals(1000, response.total());
                })
                .verifyComplete();

        var secondFlow = itemService.buy("3").then(Mono.defer(() -> itemService.getItemsInCart("3")));

        StepVerifier
                .create(secondFlow)
                .assertNext(updatedCart -> {
                    assertEquals(0, updatedCart.items().size());
                    assertEquals(0, updatedCart.total());
                })
                .verifyComplete();
    }

    @Test
    public void buy_shouldThrowExceptionIfCartIsEmpty() {
        var flow =
                itemService.modifyQuantity("3", 1L, "umb", ALPHA, 1, 5, DELETE)
                        .then(Mono.defer(() -> itemService.buy("3")));

        StepVerifier
                .create(flow)
                .expectErrorMatches(throwable -> throwable instanceof DataViolationException
                        && throwable.getMessage().equals("Cart is empty"))
                .verify();
    }
}
