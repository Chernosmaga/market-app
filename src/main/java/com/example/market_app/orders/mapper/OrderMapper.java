package com.example.market_app.orders.mapper;

import com.example.market_app.orders.dto.OrderResponseDto;
import com.example.market_app.orders.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface OrderMapper {
    @Mapping(target = "totalSum", source = "total")
    OrderResponseDto toOrderResponseDto(Order order);
}
