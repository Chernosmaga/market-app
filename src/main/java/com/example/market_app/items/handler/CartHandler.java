package com.example.market_app.items.handler;

import com.example.market_app.enums.ActionType;
import com.example.market_app.items.service.ItemService;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.HashMap;

@Component
@RequiredArgsConstructor
public class CartHandler {
    private final ItemService itemService;
    private final UtilService utilService;

    public Mono<ServerResponse> getItemsInCart(ServerRequest request) {
        var cookie = request.cookies().getFirst("sessionId");
        var sessionId = cookie != null ? cookie.getValue() : null;

        return itemService.getItemsInCart(sessionId)
                .flatMap(data -> {
                    var model = new HashMap<String, Object>();
                    model.put("items", data.items());
                    model.put("total", data.total());

                    return ServerResponse.ok()
                            .contentType(MediaType.TEXT_HTML)
                            .render("cart", model);
                });
    }

    public Mono<ServerResponse> modifyItemsQuantityInCart(ServerRequest request) {
        var cookie = request.cookies().getFirst("sessionId");
        var sessionId = cookie != null ? cookie.getValue() : null;
        var id = utilService.parseLongParam(request.pathVariable("id"), 0L);
        var action = ActionType.fromValue(request.queryParam("action").orElse("PLUS"));

        return itemService.modifyItemsQuantityInCart(sessionId, id, action)
                .flatMap(data -> {
                    var model = new HashMap<String, Object>();
                    model.put("items", data.items());
                    model.put("total", data.total());

                    return ServerResponse.ok()
                            .contentType(MediaType.TEXT_HTML)
                            .render("cart", model);
                });
    }

    public Mono<ServerResponse> buy(ServerRequest request) {
        var cookie = request.cookies().getFirst("sessionId");
        var sessionId = cookie != null ? cookie.getValue() : null;

        return itemService.buy(sessionId)
                .flatMap(id -> ServerResponse.seeOther(URI.create(String.format("/orders/%d?newOrder=true", id)))
                        .build());
    }
}
