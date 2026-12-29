package com.example.market_app.items;

import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.handler.CartHandler;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.items.service.ItemService;
import com.example.market_app.utils.UtilService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.RenderingResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static com.example.market_app.enums.ActionType.MINUS;
import static com.example.market_app.enums.ActionType.PLUS;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.AssertionsKt.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartHandlerTest {
    @Mock
    private ItemService itemService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private FileRepository fileRepository;

    private CartHandler cartHandler;
    private String sessionId;
    private CartResponseDto cart;

    @BeforeEach
    public void beforeEach() {
        var utilService = new UtilService(itemRepository, fileRepository);
        cartHandler = new CartHandler(itemService, utilService);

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
        sessionId = "test-session-id";
    }

    @Test
    public void getItemsInCart_shouldReturnNoItems() {
        when(itemService.getItemsInCart(sessionId))
                .thenReturn(Mono.just(new CartResponseDto(List.of(), 0L)));

        var request = MockServerRequest.builder()
                .cookie(new HttpCookie("sessionId", sessionId))
                .build();

        StepVerifier.create(cartHandler.getItemsInCart(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("cart", rendering.name());
                    assertTrue(rendering.model().containsKey("items"));
                    assertTrue(rendering.model().containsKey("total"));

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    assertEquals(0, items.size());
                    assertEquals(0L, rendering.model().get("total"));
                })
                .verifyComplete();
    }

    @Test
    public void getItemsInCart_shouldReturnTwoItems() {
        when(itemService.getItemsInCart(sessionId))
                .thenReturn(Mono.just(cart));

        var request = MockServerRequest.builder()
                .cookie(new HttpCookie("sessionId", sessionId))
                .build();

        StepVerifier.create(cartHandler.getItemsInCart(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("cart", rendering.name());
                    assertTrue(rendering.model().containsKey("items"));
                    assertTrue(rendering.model().containsKey("total"));

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    assertEquals(2, items.size());
                    assertEquals(1300L, rendering.model().get("total"));
                })
                .verifyComplete();
    }

    @Test
    public void modifyItemsQuantityInCart_shouldIncreaseFirstItemByOne() {
        when(itemService.modifyItemsQuantityInCart(sessionId, 1L, PLUS))
                .thenReturn(Mono.just(cart));

        var request = MockServerRequest.builder()
                .pathVariable("id", "1")
                .queryParam("action", "PLUS")
                .cookie(new HttpCookie("sessionId", sessionId))
                .build();

        StepVerifier.create(cartHandler.modifyItemsQuantityInCart(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("cart", rendering.name());
                    assertTrue(rendering.model().containsKey("items"));
                    assertTrue(rendering.model().containsKey("total"));

                    List<?> resultItems = (List<?>) rendering.model().get("items");
                    assertNotNull(resultItems);
                    assertEquals(2, resultItems.size());
                    assertEquals(1300L, rendering.model().get("total"));

                    ItemResponseDto item = assertInstanceOf(ItemResponseDto.class, resultItems.getFirst());
                    assertEquals(5, item.count());
                })
                .verifyComplete();

        verify(itemService).modifyItemsQuantityInCart(eq(sessionId), eq(1L), eq(PLUS));
    }

    @Test
    public void modifyItemsQuantityInCart_shouldDecreaseFirstItemByOne() {
        when(itemService.modifyItemsQuantityInCart(sessionId, 1L, MINUS))
                .thenReturn(Mono.just(cart));

        var request = MockServerRequest.builder()
                .pathVariable("id", "1")
                .queryParam("action", "MINUS")
                .cookie(new HttpCookie("sessionId", sessionId))
                .build();

        StepVerifier.create(cartHandler.modifyItemsQuantityInCart(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("cart", rendering.name());
                    assertTrue(rendering.model().containsKey("items"));
                    assertTrue(rendering.model().containsKey("total"));

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    assertEquals(2, items.size());
                    assertEquals(1300L, rendering.model().get("total"));

                    ItemResponseDto item = assertInstanceOf(ItemResponseDto.class, items.getFirst());
                    assertEquals(5, item.count());
                })
                .verifyComplete();

        verify(itemService).modifyItemsQuantityInCart(eq(sessionId), eq(1L), eq(MINUS));
    }

    @Test
    public void buy_shouldRedirectToOrdersTemplate() {
        lenient().when(itemService.buy(sessionId)).thenReturn(Mono.just(0L));

        var request = MockServerRequest.builder()
                .cookie(new HttpCookie("sessionId", sessionId))
                .build();

        StepVerifier.create(cartHandler.buy(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.SEE_OTHER, response.statusCode());
                    assertEquals(
                            URI.create("/orders/0?newOrder=true"),
                            response.headers().getLocation()
                    );
                })
                .verifyComplete();
    }
}
