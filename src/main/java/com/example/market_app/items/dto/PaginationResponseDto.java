package com.example.market_app.items.dto;

public record PaginationResponseDto(Integer pageSize, Integer pageNumber, Boolean hasPrevious, Boolean hasNext) {}
