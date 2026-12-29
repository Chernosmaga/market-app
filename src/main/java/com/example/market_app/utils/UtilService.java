package com.example.market_app.utils;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.files.model.File;
import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.model.OrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class UtilService {
    private final ItemRepository itemRepository;
    private final FileRepository fileRepository;

    public Mono<Item> findItem(Long id) {
        return itemRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Requested item was not found")));
    }

    public Mono<OrderResponseDto> getItemFromHistory(Order order) {
        var orderItems = order.getItems();
        if (orderItems == null || orderItems.isEmpty())
            return Mono.just(new OrderResponseDto(order.getId(), List.of(), order.getTotal()));

        var itemIds = orderItems.stream().map(OrderItem::getItemId).distinct().toList();

        return itemRepository.findAllById(itemIds)
                .collectMap(Item::getId)
                .flatMap(itemsMap -> {
                    var fileIds = itemsMap.values().stream()
                            .map(Item::getFileId).filter(Objects::nonNull).distinct().toList();

                    return fileRepository.findAllById(fileIds)
                            .collectMap(File::getId)
                            .map(filesMap -> {
                                var dtoList = orderItems.stream()
                                        .map(orderItem -> {
                                            var item = itemsMap.get(orderItem.getItemId());
                                            var file = (item != null && item.getFileId() != null)
                                                    ? filesMap.get(item.getFileId())
                                                    : null;

                                            return createDto(
                                                    item,
                                                    orderItem,
                                                    file != null ? file.getFileUrl() : null
                                            );
                                        }).toList();

                                return new OrderResponseDto(order.getId(), dtoList, order.getTotal());
                            });
                });
    }


    public int parseIntParam(String param, int defaultValue) {
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public long parseLongParam(String param, long defaultValue) {
        try {
            return Long.parseLong(param);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private ItemResponseDto createDto(Item item, OrderItem orderItem, String fileUrl) {
        return new ItemResponseDto(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                fileUrl,
                orderItem.getPriceAtPurchase(),
                orderItem.getQuantity()
        );
    }
}
