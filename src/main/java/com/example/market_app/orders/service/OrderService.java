package com.example.market_app.orders.service;

import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;

import java.util.List;

public interface OrderService {
    List<OrderResponseDto> getAll();

    OrderDataResponseDto get(Long id, Boolean newOrder);
}
