package com.example.market_app.items.mapper;

import com.example.market_app.items.dto.ItemResponseDto;
import com.example.market_app.items.model.Item;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface ItemMapper {
    @Mapping(target = "imgPath", expression = "java(item.getFile() != null ? item.getFile().getFileUrl() : null)")
    ItemResponseDto toItemResponseDto(Item item);
}
