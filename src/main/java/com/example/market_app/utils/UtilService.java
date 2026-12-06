package com.example.market_app.utils;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UtilService {
    private final ItemRepository itemRepository;

    public Item findItem(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Requested item was not found"));
    }
}
