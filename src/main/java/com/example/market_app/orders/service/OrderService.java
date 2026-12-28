package com.example.market_app.orders.service;

import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;
import reactor.core.publisher.Mono;

import java.util.List;

public interface OrderService {
    Mono<List<OrderResponseDto>> getAll();

    Mono<OrderDataResponseDto> get(Long id, Boolean newOrder);
}
