package com.example.market_app.items.controller;

import com.example.market_app.enums.ActionType;
import com.example.market_app.items.service.ItemService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class CartController {
    private final ItemService itemService;

    @GetMapping("/cart/items")
    public String getItemsInCart(HttpSession session, Model model) {
        var data = itemService.getItemsInCart(session.getId());
        model.addAttribute("items", data.items());
        model.addAttribute("total", data.total());
        return "cart";
    }

    @PostMapping("/cart/items")
    public String modifyItemsQuantityInCart(@RequestParam("id") Long id,
                                            @RequestParam("action") ActionType action,
                                            HttpSession session, Model model) {
        var data = itemService.modifyItemsQuantityInCart(session.getId(), id, action);
        model.addAttribute("items", data.items());
        model.addAttribute("total", data.total());
        return "cart";
    }

    @PostMapping("/buy")
    public String processPayment(HttpSession session) {
        var orderId = itemService.buy(session.getId());
        return "redirect:/orders/" + orderId + "?newOrder=true";
    }
}
