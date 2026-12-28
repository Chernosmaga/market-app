package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import reactor.core.publisher.Mono;

public interface ItemService {
    Mono<ItemPaginationResponseDto> search(String search, SortType sortType, int pageNumber, int pageSize);

    Mono<ItemPaginationResponseDto> modifyQuantity(String sessionId,
                                                   Long id,
                                                   String search,
                                                   SortType sort,
                                                   int pageNumber,
                                                   int pageSize,
                                                   ActionType action);

    Mono<ItemResponseDto> get(Long id);

    Mono<CartResponseDto> getItemsInCart(String sessionId);

    Mono<CartResponseDto> modifyItemsQuantityInCart(String sessionId, Long id, ActionType actionType);

    Mono<Long> buy(String sessionId);
}
