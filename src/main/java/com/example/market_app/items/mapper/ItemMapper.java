package com.example.market_app.items.mapper;

import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.model.Item;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface ItemMapper {
    ItemResponseDto toItemResponseDto(Item item);
}
