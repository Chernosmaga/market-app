package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;

public interface ItemService {
    ItemPaginationResponseDto search(String search, SortType sortType, int pageNumber, int pageSize);

    ItemPaginationResponseDto modifyQuantity(String sessionId,
                                             Long id,
                                             String search,
                                             SortType sort,
                                             int pageNumber,
                                             int pageSize,
                                             ActionType action);

    ItemResponseDto get(Long id);

    CartResponseDto getItemsInCart(String sessionId);

    CartResponseDto modifyItemsQuantityInCart(String sessionId, Long id, ActionType actionType);

    void buy(String sessionId);
}
