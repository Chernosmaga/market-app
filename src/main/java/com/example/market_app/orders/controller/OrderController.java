package com.example.market_app.orders.controller;

import com.example.market_app.orders.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public String getAll(Model model) {
        model.addAttribute("orders", orderService.getAll());
        return "orders";
    }

    @GetMapping("/{id}")
    public String get(@PathVariable("id") Long id,
                      @RequestParam(name = "newOrder", defaultValue = "false") Boolean newOrder,
                      Model model) {
        var data = orderService.get(id, newOrder);
        model.addAttribute("order", data.order());
        model.addAttribute("newOrder", data.newOrder());
        return "order";
    }
}
