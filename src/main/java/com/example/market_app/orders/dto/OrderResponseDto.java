package com.example.market_app.orders.dto;

import com.example.market_app.items.dto.ItemResponseDto;

import java.util.List;

public record OrderResponseDto(Long id, List<ItemResponseDto> items, Long totalSum) {}