package com.example.market_app.items.dto;

import com.example.market_app.enums.SortType;

import java.util.List;

public record ItemPaginationResponseDto(
        List<List<ItemResponseDto>> items,
        String search,
        SortType sort,
        PaginationResponseDto paging) {}