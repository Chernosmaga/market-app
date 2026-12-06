package com.example.market_app.items.service;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.file.model.File;
import com.example.market_app.file.repository.FileRepository;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.dto.PaginationResponseDto;
import com.example.market_app.items.mapper.ItemMapper;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.market_app.enums.ActionType.PLUS;
import static org.springframework.transaction.annotation.Propagation.REQUIRES_NEW;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final FileRepository fileRepository;
    private final UtilService utilService;
    private final ItemMapper itemMapper;

    @Override
    public ItemPaginationResponseDto search(String search, SortType sortType, int pageNumber, int pageSize) {
        return searchItems(search, sortType, pageNumber, pageSize);
    }

    @Override
    @Transactional(propagation = REQUIRES_NEW)
    public ItemPaginationResponseDto modifyQuantity(Long id,
                                                    String search,
                                                    SortType sort,
                                                    int pageNumber,
                                                    int pageSize,
                                                    ActionType action) {
        Item item = utilService.findItem(id);
        item.setCount(action.equals(PLUS) ? item.getCount() + 1 : item.getCount() - 1);

        return searchItems(search, sort, pageNumber, pageSize);
    }

    @Override
    public ItemResponseDto get(Long id) {
        return itemMapper.toItemResponseDto(utilService.findItem(id));
    }

    private ItemPaginationResponseDto searchItems(String search, SortType sortType, int pageNumber, int pageSize) {
        Sort sort = switch (sortType) {
            case ALPHA -> Sort.by(Sort.Direction.ASC, "title");
            case PRICE -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.ASC, "id");
        };
        Page<Item> items =
                itemRepository.searchItems(search, PageRequest.of(pageNumber - 1, pageSize, sort));

        return new ItemPaginationResponseDto(
                items.getContent().stream().map(i -> {
                    ItemResponseDto toResponse = itemMapper.toItemResponseDto(i);
                    File file = fileRepository.findByItemId(i.getId()).orElse(null);
                    return toResponse.withImgPath(file != null ? file.getFileUrl() : null);
                }).toList(),
                search, sortType, new PaginationResponseDto(
                pageSize, pageNumber, items.hasPrevious(), items.hasNext()));
    }
}
