package com.example.market_app.orders.service;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.mapper.OrderMapper;
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Override
    public List<OrderResponseDto> getAll() {
        return orderRepository.findAllOrders().stream().map(orderMapper::toOrderResponseDto).toList();
    }

    @Override
    public OrderDataResponseDto get(Long id, Boolean newOrder) {
        Order order = orderRepository.findWithItems(id)
                .orElseThrow(() -> new NotFoundException("Requested order was not found"));
        return new OrderDataResponseDto(orderMapper.toOrderResponseDto(order), newOrder);
    }
}
