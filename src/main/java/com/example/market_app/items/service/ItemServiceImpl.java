package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.exception.DataViolationException;
import com.example.market_app.files.model.File;
import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.dto.PaginationResponseDto;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.dto.CartItem;
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.model.OrderItem;
import com.example.market_app.orders.repository.OrderItemRepository;
import com.example.market_app.orders.repository.OrderRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UtilService utilService;
    private final FileRepository fileRepository;

    private final Lock lock = new ReentrantLock(true);
    private final Map<String, Map<Long, CartItem>> carts = new ConcurrentHashMap<>();

    @Override
    public Mono<ItemPaginationResponseDto> search(String search, SortType sortType, int pageNumber, int pageSize) {
        return searchItems(search, sortType, pageNumber, pageSize);
    }

    @Override
    public Mono<ItemPaginationResponseDto> modifyQuantity(String sessionId,
                                                    Long id,
                                                    String search,
                                                    SortType sort,
                                                    int pageNumber,
                                                    int pageSize,
                                                    ActionType action) {
        return modify(sessionId, id, action).then(Mono.defer(() -> searchItems(search, sort, pageNumber, pageSize)));
    }

    @Override
    public Mono<ItemResponseDto> get(Long id) {
        return utilService.findItem(id)
                .flatMap(item -> Mono.justOrEmpty(item.getFileId())
                        .flatMap(fileRepository::findById)
                        .map(File::getFileUrl)
                        .map(fileUrl -> new ItemResponseDto(
                                item.getId(),
                                item.getTitle(),
                                item.getDescription(),
                                fileUrl,
                                item.getPrice(),
                                item.getCount()))
                        .defaultIfEmpty(new ItemResponseDto(
                                item.getId(),
                                item.getTitle(),
                                item.getDescription(),
                                null,
                                item.getPrice(),
                                item.getCount())));
    }

    @Override
    public Mono<CartResponseDto> getItemsInCart(String sessionId) {
        return getOrCreateCart(sessionId);
    }

    @Override
    public Mono<CartResponseDto> modifyItemsQuantityInCart(String sessionId, Long id, ActionType actionType) {
        return modify(sessionId, id, actionType).then(Mono.defer(() -> getOrCreateCart(sessionId)));
    }

    @Override
    public Mono<Long> buy(String sessionId) {
        lock.lock();
        Mono<Long> orderId;
        try {
            Map<Long, CartItem> cartItems = carts.get(sessionId);
            if (cartItems.isEmpty()) throw new DataViolationException("Cart is empty");
            Order order = new Order();

            orderId = orderRepository.save(order)
                    .flatMap(saved -> {
                        var itemsFlux = Flux.fromIterable(cartItems.values())
                                .flatMap(cartItem -> itemRepository.findById(cartItem.itemId())
                                        .switchIfEmpty(Mono.empty())
                                        .map(i -> new OrderItem(null,
                                                i.getId(),
                                                saved.getId(),
                                                cartItem.purchasedPrice(),
                                                cartItem.quantity(),
                                                LocalDateTime.now()))).cache();
                        var savedItemsMono = orderItemRepository.saveAll(itemsFlux).collectList();
                        var total = itemsFlux.map(OrderItem::getPriceAtPurchase).reduce(Long::sum);

                        return Mono.zip(savedItemsMono, total)
                                .flatMap(tuple -> {
                                    saved.setTotal(tuple.getT2());
                                    saved.setItems(tuple.getT1());
                                    return orderRepository.save(saved);
                                });
                    }).doOnSuccess(_ -> carts.remove(sessionId)).map(Order::getId);
        } finally {
            lock.unlock();
        }
        return orderId;
    }

    private Mono<ItemPaginationResponseDto> searchItems(String search, SortType sortType, int pageNumber, int pageSize) {
        var sort = switch (sortType) {
            case ALPHA -> Sort.by(Sort.Direction.ASC, "title");
            case PRICE -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.ASC, "id");
        };
        var pageable = PageRequest.of(pageNumber - 1, pageSize, sort);
        var items = itemRepository
                .findByDescriptionContainingIgnoreCaseOrTitleContainingIgnoreCase(search, search, pageable)
                .collectList();

        var count = itemRepository.countByDescriptionContainingIgnoreCaseOrTitleContainingIgnoreCase(search, search);

        return Mono.zip(items, count)
                .flatMap(tuple -> {
                    var itemsList = tuple.getT1();
                    var page = new PageImpl<>(itemsList, pageable, tuple.getT2());
                    var fileIds = itemsList.stream().map(Item::getFileId).filter(Objects::nonNull).distinct().toList();
                    Mono<Map<Long, File>> files = fileIds.isEmpty()
                            ? Mono.just(Map.of())
                            : fileRepository.findAllById(fileIds).collectMap(File::getId);

                    return files.map(filesMap -> {
                        var groupedList = partitionListSync(itemsList, 3)
                                .stream()
                                .map(list -> list.stream()
                                        .map(i -> {
                                            var file = i.getFileId() != null ? filesMap.get(i.getFileId()) : null;

                                            return new ItemResponseDto(
                                                    i.getId(),
                                                    i.getTitle(),
                                                    i.getDescription(),
                                                    file != null ? file.getFileUrl() : null,
                                                    i.getPrice(),
                                                    i.getCount());
                                        }).toList())
                                .toList();

                        return new ItemPaginationResponseDto(
                                groupedList,
                                search,
                                sortType,
                                new PaginationResponseDto(
                                        pageSize,
                                        pageNumber,
                                        page.hasPrevious(),
                                        page.hasNext()));
                    });
                });
    }

    private Mono<Void> modify(String sessionId, Long itemId, ActionType actionType) {
        return utilService.findItem(itemId).flatMap(item -> {
            var itemsInCart = carts.computeIfAbsent(sessionId, _ -> new ConcurrentHashMap<>());
            var cartItem = itemsInCart
                    .getOrDefault(item.getId(), new CartItem(item.getId(), 0L, 0));

            Mono<Item> updated;

            switch (actionType) {
                case PLUS -> {
                    if (item.getCount() == 0) throw new DataViolationException("No items available");
                    item.setCount(item.getCount() - 1);
                    itemsInCart.put(item.getId(), new CartItem(
                            item.getId(),
                            item.getPrice() + cartItem.purchasedPrice(),
                            cartItem.quantity() + 1));

                    carts.put(sessionId, itemsInCart);
                    updated = itemRepository.save(item);
                }
                case MINUS -> {
                    if (cartItem.quantity() > 0) {
                        item.setCount(item.getCount() + 1);
                        var newQty = cartItem.quantity() - 1;
                        if (newQty == 0) {
                            itemsInCart.remove(item.getId());
                        } else {
                            itemsInCart.put(item.getId(), new CartItem(
                                    item.getId(),
                                    cartItem.purchasedPrice() - item.getPrice(),
                                    newQty
                            ));
                        }
                        updated = itemRepository.save(item);
                    } else {
                        updated = Mono.just(item);
                    }
                }
                case DELETE -> {
                    if (cartItem.quantity() > 0) {
                        item.setCount(item.getCount() + cartItem.quantity());
                        itemsInCart.remove(item.getId());
                        updated = itemRepository.save(item);
                    } else {
                        updated = Mono.just(item);
                    }
                }

                default -> updated = Mono.just(item);
            }

            return updated.then(Mono.empty());
        });
    }

    private Mono<CartResponseDto> getOrCreateCart(String sessionId) {
        var cartItems = carts.get(sessionId);

        if (cartItems == null || cartItems.isEmpty()) return Mono.just(new CartResponseDto(List.of(), 0L));

        var itemIds = Flux.fromIterable(cartItems.values()).map(CartItem::itemId);

        return itemRepository.findAllById(itemIds)
                .collectList()
                .flatMap(items -> {
                    var fileIds = items.stream().map(Item::getFileId).filter(Objects::nonNull).distinct().toList();

                    return fileRepository.findAllById(fileIds)
                            .collectMap(File::getId)
                            .map(filesMap -> {
                                var dtoList = items.stream()
                                        .map(item -> {
                                            var file = item.getFileId() != null ? filesMap.get(item.getFileId()) : null;
                                            var cartItem = cartItems.get(item.getId());

                                            return new ItemResponseDto(
                                                    item.getId(),
                                                    item.getTitle(),
                                                    item.getDescription(),
                                                    file != null ? file.getFileUrl() : null,
                                                    cartItem != null ? cartItem.purchasedPrice() : 0L,
                                                    cartItem != null ? cartItem.quantity() : 0
                                            );
                                        })
                                        .toList();

                                long total = dtoList.stream()
                                        .mapToLong(ItemResponseDto::price)
                                        .sum();

                                return new CartResponseDto(dtoList, total);
                            });
                });
    }

    private <T> List<List<T>> partitionListSync(List<T> list, int size) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }

        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            partitions.add(new ArrayList<>(list.subList(i, end)));
        }
        return partitions;
    }
}
