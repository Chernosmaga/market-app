package com.example.market_app.items.controller;

import com.example.market_app.enums.ActionType;
import com.example.market_app.enums.SortType;
import com.example.market_app.items.service.ItemService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService itemService;

    @GetMapping
    public String search(@RequestParam(name = "search", required = false) String search,
                         @RequestParam(name = "sort", required = false, defaultValue = "NO") SortType sort,
                         @RequestParam(name = "pageNumber", defaultValue = "1") int pageNumber,
                         @RequestParam(name = "pageSize", defaultValue = "5") int pageSize,
                         Model model) {
        var data = itemService.search(search, sort, pageNumber, pageSize);
        model.addAttribute("items", data.items());
        model.addAttribute("search", data.search());
        model.addAttribute("sort", data.sort());
        model.addAttribute("paging", data.paging());
        return "items";
    }

    @PostMapping("/{id}")
    public String modifyQuantity(@PathVariable("id") Long id,
                                 @RequestParam(name = "search", required = false, defaultValue = "") String search,
                                 @RequestParam(name = "sort", required = false, defaultValue = "NO") SortType sort,
                                 @RequestParam(name = "pageNumber", defaultValue = "1") int pageNumber,
                                 @RequestParam(name = "pageSize", defaultValue = "5") int pageSize,
                                 @RequestParam("action") ActionType action,
                                 HttpSession session, Model model) {
        itemService.modifyQuantity(session.getId(), id, search, sort, pageNumber, pageSize, action);
        return "redirect:/items?search=" + search + "&sort=" +
                sort + "&pageNumber=" + pageNumber + "&pageSize=" + pageSize;
    }

    @GetMapping("/{id}")
    public String get(@PathVariable("id") Long id, Model model) {
        model.addAttribute("item", itemService.get(id));
        return "item";
    }
}
