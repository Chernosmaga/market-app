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
import com.example.market_app.orders.model.Order;
import com.example.market_app.orders.repository.OrderRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import static com.example.market_app.enums.ActionType.MINUS;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final UtilService utilService;
    private final ItemMapper itemMapper;

    private final Lock lock = new ReentrantLock(true);
    private final Map<String, List<Item>> carts = new ConcurrentHashMap<>();

    @Override
    public ItemPaginationResponseDto search(String search, SortType sortType, int pageNumber, int pageSize) {
        return searchItems(search, sortType, pageNumber, pageSize);
    }

    @Override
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
        return getResponse(sessionId);
    }

    @Override
    public CartResponseDto modifyItemsQuantityInCart(String sessionId, Long id, ActionType actionType) {
        modify(sessionId, id, actionType);
        return getResponse(sessionId);
    }

    @Override
    @Transactional(rollbackFor = DataViolationException.class)
    public Long buy(String sessionId) {
        lock.lock();
        Long orderId;
        try {
            List<Item> items = carts.get(sessionId);
            if (items == null) throw new DataViolationException("Cart is empty");
            Order order = new Order();
            order.setItems(items);
            order.setTotal(items.stream().mapToLong(Item::getPrice).sum());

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

    @Transactional
    private void modify(String sessionId, Long itemId, ActionType actionType) {
        lock.lock();
        try {
            Item item = utilService.findItem(itemId);

            if (item.getCount() == 0) throw new DataViolationException("No items available");

            List<Item> items = carts.get(sessionId);
            if (items == null) items = new ArrayList<>();
            items.add(item);
            carts.put(sessionId, items);

            item.setCount(MINUS.equals(actionType) ? item.getCount() + 1 : item.getCount() - 1);
            itemRepository.save(item);
        } finally {
            lock.unlock();
        }
    }

    private CartResponseDto getResponse(String sessionId) {
        List<Item> items = carts.get(sessionId);

        if (items == null) return new CartResponseDto(List.of(), 0L);

        return new CartResponseDto(
                items.stream().map(itemMapper::toItemResponseDto).collect(Collectors.toCollection(ArrayList::new)),
                items.stream().mapToLong(Item::getPrice).sum());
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
