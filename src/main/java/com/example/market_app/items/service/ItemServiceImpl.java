package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.exception.DataViolationException;
import com.example.market_app.items.dto.CartResponseDto;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.dto.PaginationResponseDto;
import com.example.market_app.items.mapper.ItemMapper;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.orders.dto.CartItem;
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.model.OrderItem;
import com.example.market_app.orders.repository.OrderItemRepository;
import com.example.market_app.orders.repository.OrderRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UtilService utilService;
    private final ItemMapper itemMapper;

    private final Lock lock = new ReentrantLock(true);
    private final Map<String, Map<Long, CartItem>> carts = new ConcurrentHashMap<>();

    @Override
    public ItemPaginationResponseDto search(String search, SortType sortType, int pageNumber, int pageSize) {
        return searchItems(search, sortType, pageNumber, pageSize);
    }

    @Override
    @Transactional
    public ItemPaginationResponseDto modifyQuantity(String sessionId,
                                                    Long id,
                                                    String search,
                                                    SortType sort,
                                                    int pageNumber,
                                                    int pageSize,
                                                    ActionType action) {
        modify(sessionId, id, action);
        return searchItems(search, sort, pageNumber, pageSize);
    }

    @Override
    public ItemResponseDto get(Long id) {
        return itemMapper.toItemResponseDto(utilService.findItem(id));
    }

    @Override
    public CartResponseDto getItemsInCart(String sessionId) {
        return getOrCreateCart(sessionId);
    }

    @Override
    @Transactional
    public CartResponseDto modifyItemsQuantityInCart(String sessionId, Long id, ActionType actionType) {
        modify(sessionId, id, actionType);
        return getOrCreateCart(sessionId);
    }

    @Override
    @Transactional(rollbackFor = DataViolationException.class)
    public Long buy(String sessionId) {
        lock.lock();
        Long orderId;
        try {
            Map<Long, CartItem> cartItems = carts.get(sessionId);
            if (cartItems == null) throw new DataViolationException("Cart is empty");
            Order order = new Order();
            var itemsForOrder = orderItemRepository.saveAll(cartItems.values().stream()
                    .map(i -> {
                        Optional<Item> optItem = itemRepository.findById(i.itemId());
                        return optItem.map(item -> new OrderItem(null, item, i.purchasedPrice(),
                                        i.quantity(), LocalDateTime.now()))
                                .orElse(null);
                    }).filter(Objects::nonNull).toList());
            order.setItems(itemsForOrder);
            order.setTotal(itemsForOrder.stream().mapToLong(OrderItem::getPriceAtPurchase).sum());

            Order saved = orderRepository.save(order);
            orderId = saved.getId();
            carts.remove(sessionId);
        } finally {
            lock.unlock();
        }
        return orderId;
    }

    private ItemPaginationResponseDto searchItems(String search, SortType sortType, int pageNumber, int pageSize) {
        Sort sort = switch (sortType) {
            case ALPHA -> Sort.by(Sort.Direction.ASC, "title");
            case PRICE -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.ASC, "id");
        };
        Page<Item> items =
                itemRepository.searchItems(search, PageRequest.of(pageNumber - 1, pageSize, sort));

        List<List<ItemResponseDto>> groupedItems =
                partitionList(items.stream().map(itemMapper::toItemResponseDto).toList(), 3);

        return new ItemPaginationResponseDto(
                groupedItems,
                search, sortType, new PaginationResponseDto(
                pageSize, pageNumber, items.hasPrevious(), items.hasNext()));
    }

    private void modify(String sessionId, Long itemId, ActionType actionType) {
        lock.lock();
        try {
            Item item = utilService.findItem(itemId);
            Map<Long, CartItem> itemsInCart = carts.get(sessionId);
            if (itemsInCart == null) itemsInCart = new HashMap<>();
            CartItem itemInCart = itemsInCart.get(item.getId());
            if (itemInCart == null) itemInCart = new CartItem(item.getId(), 0L, 0);

            switch (actionType) {
                case PLUS -> {
                    if (item.getCount() == 0) throw new DataViolationException("No items available");
                    item.setCount(item.getCount() - 1);
                    itemsInCart.put(item.getId(), new CartItem(item.getId(),
                            item.getPrice() + itemInCart.purchasedPrice(),
                            itemInCart.quantity() + 1));
                    carts.put(sessionId, itemsInCart);
                }
                case MINUS -> {
                    item.setCount(item.getCount() + 1);
                    itemsInCart.put(item.getId(), new CartItem(item.getId(),
                            itemInCart.purchasedPrice() - item.getPrice(),
                            itemInCart.quantity() - 1));
                    carts.put(sessionId, itemsInCart);
                }
                case DELETE -> {
                    for (CartItem ca : itemsInCart.values()) {
                        itemRepository.updateItemQuantity(ca.itemId(), ca.quantity());
                    }
                    itemsInCart.remove(item.getId());
                }
            }

            itemRepository.save(item);
        } finally {
            lock.unlock();
        }
    }

    private CartResponseDto getOrCreateCart(String sessionId) {
        Map<Long, CartItem> items = carts.get(sessionId);

        if (items == null) return new CartResponseDto(List.of(), 0L);

        return new CartResponseDto(
                items.values().stream()
                        .map(i -> {
                            Optional<Item> optItem = itemRepository.findById(i.itemId());
                            return optItem.map(item -> new ItemResponseDto(item.getId(),
                                            item.getTitle(),
                                            item.getDescription(),
                                            item.getFile() != null ? item.getFile().getFileUrl() : null,
                                            i.purchasedPrice(),
                                            i.quantity()))
                                    .orElse(null);
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toCollection(ArrayList::new)),
                items.values().stream().mapToLong(CartItem::purchasedPrice).sum());
    }

    private <T> List<List<T>> partitionList(List<T> list, int size) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            partitions.add(new ArrayList<>(list.subList(i, end)));
        }
        return partitions;
    }
}
