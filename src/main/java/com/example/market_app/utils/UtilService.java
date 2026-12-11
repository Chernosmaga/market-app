package com.example.market_app.utils;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UtilService {
    private final ItemRepository itemRepository;

    public Item findItem(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Requested item was not found"));
    }

    public OrderResponseDto getItemFromHistory(Order order) {
        List<ItemResponseDto> orderItems = order.getItems().stream().map(item -> {
            Item realItem = item.getItem();
            return new ItemResponseDto(realItem.getId(),
                    realItem.getTitle(),
                    realItem.getDescription(),
                    realItem.getFile().getFileUrl(),
                    item.getPriceAtPurchase(),
                    item.getQuantity());
        }).toList();

        return new OrderResponseDto(order.getId(), orderItems, order.getTotal());
    }
}
