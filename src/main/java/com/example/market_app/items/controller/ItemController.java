package com.example.market_app.items.controller;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.items.dto.ItemPaginationResponseDto;
import com.example.market_app.items.dto.ItemResponseDto;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/items")
public class ItemController {

    //GET /?search=[search]&sort=[sort]&pageNumber=[pageNumber]&pageSize=[pageSize]
    //GET /items?search=[search]&sort=[sort]&pageNumber=[pageNumber]&pageSize=[pageSize]
    // возвращает шщаблон item
    @GetMapping
    public ItemPaginationResponseDto search(@RequestParam(name = "search", required = false) String search,
                                            @RequestParam(name = "sort", required = false) SortType sort,
                                            @RequestParam(name = "pageNumber", defaultValue = "1") int pageNumber,
                                            @RequestParam(name = "pageSize", defaultValue = "5") int pageSize) {
        return null;
    }

    //Редирект: redirect:/items?search=[search]&sort=[sort]&pageNumber=[pageNumber]&pageSize=[pageSize],
    // где [параметр] — параметры, пришедшие в запросе.
    @PostMapping("/{id}")
    public ItemResponseDto modifyQuantity(@PathVariable("id") Long id,
                                          @RequestParam(name = "search", required = false) String search,
                                          @RequestParam(name = "sort", required = false) SortType sort,
                                          @RequestParam(name = "pageNumber", defaultValue = "1") int pageNumber,
                                          @RequestParam(name = "pageSize", defaultValue = "5") int pageSize,
                                          @RequestParam("action") ActionType action) {
        return null;
    }

    // возвращает шаблон item
    @GetMapping("/{id}")
    public ItemResponseDto get(@PathVariable("id") Long id) {
        return null;
    }
}
