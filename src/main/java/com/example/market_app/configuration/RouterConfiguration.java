package com.example.market_app.configuration;

import com.example.market_app.items.handler.CartHandler;
import com.example.market_app.items.handler.ItemHandler;
import com.example.market_app.orders.handler.OrderHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class RouterConfiguration {

    @Bean
    public RouterFunction<ServerResponse> itemRouter(ItemHandler itemHandler) {
        return RouterFunctions.route()
                .path("/items", builder -> builder
                        .POST("/{id}", itemHandler::modifyQuantity)
                        .GET("", itemHandler::search)
                        .GET("/{id}", itemHandler::get))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> cartRouter(CartHandler cartHandler) {
        return RouterFunctions.route()
                .path("/cart/items", builder -> builder
                        .GET("", cartHandler::getItemsInCart)
                        .POST("", cartHandler::modifyItemsQuantityInCart))
                .path("/buy", builder -> builder
                        .POST("", cartHandler::buy))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderRouter(OrderHandler orderHandler) {
        return RouterFunctions.route()
                .path("/orders", builder -> builder
                        .GET("", orderHandler::getAll)
                        .GET("/{id}", orderHandler::get))
                .build();
    }
}