package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;

public interface ItemService {
    ItemPaginationResponseDto search(String search, SortType sortType, int pageNumber, int pageSize);

    ItemPaginationResponseDto modifyQuantity(Long id,
                                             String search,
                                             SortType sort,
                                             int pageNumber,
                                             int pageSize,
                                             ActionType action);

    ItemResponseDto get(Long id);
}
