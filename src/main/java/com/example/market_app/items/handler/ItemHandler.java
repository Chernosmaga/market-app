package com.example.market_app.items.handler;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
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
public class ItemHandler {
    private final ItemService itemService;
    private final UtilService utilService;

    public Mono<ServerResponse> search(ServerRequest request) {
        var search = request.queryParam("search").orElse("");
        var sort = SortType.fromValue(request.queryParam("sort").orElse("NO"));
        var pageNumber = utilService.parseIntParam(request.queryParam("pageNumber").orElse(null), 1);
        var pageSize = utilService.parseIntParam(request.queryParam("pageSize").orElse(null), 5);

        return itemService.search(search, sort, pageNumber, pageSize)
                .flatMap(data -> {
                    var model = new HashMap<String, Object>();
                    model.put("items", data.items());
                    model.put("search", data.search());
                    model.put("sort", data.sort());
                    model.put("paging", data.paging());

                    return ServerResponse.ok()
                            .contentType(MediaType.TEXT_HTML)
                            .render("items", model);
                });
    }

    public Mono<ServerResponse> modifyQuantity(ServerRequest request) {
        var cookie = request.cookies().getFirst("sessionId");
        var sessionId = cookie != null ? cookie.getValue() : null;
        var id = utilService.parseLongParam(request.pathVariable("id"), 0L);
        var search = request.queryParam("search").orElse("");
        var sort = SortType.fromValue(request.queryParam("sort").orElse("NO"));
        var pageNumber = utilService.parseIntParam(request.queryParam("pageNumber").orElse(null), 1);
        var pageSize = utilService.parseIntParam(request.queryParam("pageSize").orElse(null), 5);
        var action = ActionType.fromValue(request.queryParam("action").orElse("PLUS"));

        return itemService.modifyQuantity(sessionId, id, search, sort, pageNumber, pageSize, action)
                .then(ServerResponse.seeOther(
                        URI.create(String.format("/items?search=%s&sort=%s&pageNumber=%d&pageSize=%d",
                                search, sort, pageNumber, pageSize)))
                        .build());
    }

    public Mono<ServerResponse> get(ServerRequest request) {
        var id = utilService.parseLongParam(request.pathVariable("id"), 0L);

        return itemService.get(id).flatMap(data -> {
            var model = new HashMap<String, Object>();
            model.put("item", data);

            return ServerResponse.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .render("item", model);
        });
    }
}
