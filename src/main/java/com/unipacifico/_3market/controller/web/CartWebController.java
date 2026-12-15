package com.unipacifico._3market.controller.web;

import com.unipacifico._3market.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartWebController {

    private final CartService cartService;

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        return "cart/cart";
    }

    @PostMapping("/add")
    public String addItem(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session,
            RedirectAttributes attrs) {
        try {
            cartService.addItem(session, productId, quantity);
            attrs.addFlashAttribute("success", "Producto agregado al carrito");
        } catch (Exception e) {
            attrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{itemId}")
    public String removeItem(@PathVariable Long itemId, HttpSession session) {
        cartService.removeItem(session, itemId);
        return "redirect:/cart";
    }

    @PostMapping("/update/{itemId}")
    public String updateQuantity(
            @PathVariable Long itemId,
            @RequestParam int quantity,
            HttpSession session) {
        cartService.updateQuantity(session, itemId, quantity);
        return "redirect:/cart";
    }
}
