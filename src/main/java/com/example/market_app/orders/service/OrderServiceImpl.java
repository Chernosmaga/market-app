package com.example.market_app.orders.service;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.orders.dto.OrderDataResponseDto;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.repository.OrderItemRepository;
import com.example.market_app.orders.repository.OrderRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UtilService utilService;

    @Override
    public Mono<List<OrderResponseDto>> getAll() {
        return orderRepository.findAll()
                .flatMap(utilService::getItemFromHistory)
                .collectList();
    }

    @Override
    public Mono<OrderDataResponseDto> get(Long id, Boolean newOrder) {
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Requested order was not found")))
                .flatMap(order -> orderItemRepository.findByOrderId(order.getId())
                        .collectList()
                        .map(items -> {
                            order.setItems(items);
                            return order;
                        })
                )
                .flatMap(utilService::getItemFromHistory)
                .map(orderDto -> new OrderDataResponseDto(orderDto, newOrder));
    }
}
