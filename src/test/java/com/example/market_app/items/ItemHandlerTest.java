package com.example.market_app.items;

import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.dto.PaginationResponseDto;
import com.example.market_app.items.handler.ItemHandler;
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
import java.util.Comparator;
import java.util.List;

import static com.example.market_app.enums.ActionType.MINUS;
import static com.example.market_app.enums.ActionType.PLUS;
import static com.example.market_app.enums.SortType.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ItemHandlerTest {
    @Mock
    private ItemService itemService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private FileRepository fileRepository;

    private ItemHandler itemHandler;

    @BeforeEach
    public void beforeEach() {
        var utilService = new UtilService(itemRepository, fileRepository);
        itemHandler = new ItemHandler(itemService, utilService);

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
                .sorted(Comparator.comparing(ItemResponseDto::price, Comparator.naturalOrder()))
                .toList();

        lenient().when(itemService.search("test", NO, 1, 5))
                .thenReturn(Mono.just(new ItemPaginationResponseDto(List.of(List.of()), "test", NO, paging)));
        lenient().when(itemService.search("", NO, 1, 5))
                .thenReturn(Mono.just(new ItemPaginationResponseDto(items, "", NO, paging)));
        lenient().when(itemService.search("", ALPHA, 1, 5))
                .thenReturn(Mono.just(new ItemPaginationResponseDto(items, "", ALPHA, paging)));
        lenient().when(itemService.search("", PRICE, 1, 5))
                .thenReturn(Mono.just(new ItemPaginationResponseDto(List.of(sortedItemsByPrice), "", PRICE, paging)));

        lenient().when(itemService.modifyQuantity(any(), eq(1L), eq(""), eq(NO), eq(1), eq(5), any()))
                .thenReturn(Mono.just(new ItemPaginationResponseDto(items, "", NO, paging)));

        lenient().when(itemService.get(1L)).thenReturn(Mono.just(umbrella));
    }

    @Test
    public void search_shouldReturnNoItems() {
        var request = MockServerRequest.builder()
                .queryParam("search", "test")
                .build();

        StepVerifier.create(itemHandler.search(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("items", rendering.name());
                    assertTrue(rendering.model().containsKey("items"));
                    assertTrue(rendering.model().containsKey("search"));
                    assertTrue(rendering.model().containsKey("sort"));
                    assertTrue(rendering.model().containsKey("paging"));

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    for (Object row : items) {
                        List<?> rowList = assertInstanceOf(List.class, row);
                        assertTrue(rowList.isEmpty());
                    }
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldReturnTwoItems() {
        var request = MockServerRequest.builder()
                .queryParam("search", "")
                .build();

        StepVerifier.create(itemHandler.search(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("items", rendering.name());

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    List<?> rowList = assertInstanceOf(List.class, items.getFirst());
                    assertEquals(2, rowList.size());
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldReturnTwoItemsSortedByTitleAsc() {
        var request = MockServerRequest.builder()
                .queryParam("search", "")
                .queryParam("sort", "ALPHA")
                .build();

        StepVerifier.create(itemHandler.search(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("items", rendering.name());

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    List<?> rowList = assertInstanceOf(List.class, items.getFirst());
                    assertEquals(2, rowList.size());

                    var cap = assertInstanceOf(ItemResponseDto.class, rowList.getFirst());
                    assertEquals("cap", cap.title());
                    var umbrella = assertInstanceOf(ItemResponseDto.class, rowList.get(1));
                    assertEquals("umbrella", umbrella.title());
                })
                .verifyComplete();
    }

    @Test
    public void search_shouldReturnTwoItemsSortedByPriceDesc() {
        var request = MockServerRequest.builder()
                .queryParam("search", "")
                .queryParam("sort", "PRICE")
                .build();

        StepVerifier.create(itemHandler.search(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("items", rendering.name());

                    List<?> items = (List<?>) rendering.model().get("items");
                    assertNotNull(items);
                    List<?> rowList = assertInstanceOf(List.class, items.getFirst());
                    assertEquals(2, rowList.size());

                    var umbrella = assertInstanceOf(ItemResponseDto.class, rowList.getFirst());
                    assertEquals(500L, umbrella.price());
                    var cap = assertInstanceOf(ItemResponseDto.class, rowList.get(1));
                    assertEquals(800L, cap.price());
                })
                .verifyComplete();
    }

    @Test
    public void modifyQuantity_shouldIncreaseItemByOneInCart() {
        var request = MockServerRequest.builder()
                .pathVariable("id", "1")
                .queryParam("action", "PLUS")
                .cookie(new HttpCookie("sessionId", "2"))
                .build();

        StepVerifier.create(itemHandler.modifyQuantity(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.SEE_OTHER, response.statusCode());
                    assertEquals(
                            URI.create("/items?search=&sort=NO&pageNumber=1&pageSize=5"),
                            response.headers().getLocation()
                    );
                })
                .verifyComplete();

        verify(itemService).modifyQuantity("2", 1L, "", NO, 1, 5, PLUS);
    }

    @Test
    public void modifyQuantity_shouldDecreaseItemByOneInCart() {
        var request = MockServerRequest.builder()
                .pathVariable("id", "1")
                .queryParam("action", "MINUS")
                .cookie(new HttpCookie("sessionId", "1"))
                .build();

        StepVerifier.create(itemHandler.modifyQuantity(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.SEE_OTHER, response.statusCode());
                    assertEquals(
                            URI.create("/items?search=&sort=NO&pageNumber=1&pageSize=5"),
                            response.headers().getLocation()
                    );
                })
                .verifyComplete();

        verify(itemService).modifyQuantity("1", 1L, "", NO, 1, 5, MINUS);
    }

    @Test
    public void get_shouldReturnItem() {
        var request = MockServerRequest.builder()
                .pathVariable("id", "1")
                .build();

        StepVerifier.create(itemHandler.get(request))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.statusCode());
                    var rendering = assertInstanceOf(RenderingResponse.class, response);
                    assertEquals("item", rendering.name());

                    var item = assertInstanceOf(ItemResponseDto.class, rendering.model().get("item"));
                    assertEquals(5, item.count());
                })
                .verifyComplete();
    }
}

