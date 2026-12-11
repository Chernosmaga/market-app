package com.example.market_app.items.dto;

import java.util.List;

public record CartResponseDto(List<ItemResponseDto> items, Long total) {}
