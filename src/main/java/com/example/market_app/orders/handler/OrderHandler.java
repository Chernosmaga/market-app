package com.example.market_app.orders.handler;

import com.example.market_app.orders.service.OrderService;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderHandler {
    private final OrderService orderService;
    private final UtilService utilService;

    public Mono<ServerResponse> getAll(ServerRequest request) {

        return orderService.getAll()
                .defaultIfEmpty(List.of())
                .flatMap(data -> {
                    var model = new HashMap<String, Object>();
                    model.put("orders", data);

                    return ServerResponse.ok()
                            .contentType(MediaType.TEXT_HTML)
                            .render("orders", model);
                });
    }

    public Mono<ServerResponse> get(ServerRequest request) {
        var id = utilService.parseLongParam(request.queryParam("id").orElse(null), 0L);
        var newOrder = Boolean.parseBoolean(request.queryParam("newOrder").orElse("false"));

        return orderService.get(id, newOrder)
                .flatMap(data -> {
                    var model = new HashMap<String, Object>();
                    model.put("order", data.order());
                    model.put("newOrder", data.newOrder());

                    return ServerResponse.ok()
                            .contentType(MediaType.TEXT_HTML)
                            .render("order", model);
                });
    }
}
