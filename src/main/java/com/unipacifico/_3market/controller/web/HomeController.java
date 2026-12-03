package com.unipacifico._3market.controller.web;

import java.util.Optional;

import com.unipacifico._3market.service.CategoryService;
import com.unipacifico._3market.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.unipacifico._3market.dto.UserDto;
import com.unipacifico._3market.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final UserService userService;
    private final ProductService productService;
    private final CategoryService categoryService;

     @GetMapping({"/", "/home"})
    public String home() {
        Optional<UserDto> usuriousOpt = userService.getUsersAuthention();

        if (usuriousOpt.isPresent()) {
            UserDto userDto = usuriousOpt.get();

            if (userDto.hasRole("ROLE_ADMIN")) {
                return "redirect:admin/dashboard";
            }
            if (userDto.hasRole("ROLE_VENDEDOR")) {
                return "redirect:/vendedor/products/new";
            }
        }

        return "redirect:/catalog";
    }

    @GetMapping("/catalog")
    public String catalog(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            Model model) {

        if (search != null && !search.isBlank()) {
            model.addAttribute("products", productService.search(search));
            model.addAttribute("search", search);
        } else if (categoryId != null) {
            model.addAttribute("products", productService.findByCategory(categoryId));
            model.addAttribute("selectedCategory", categoryId);
        } else {
            model.addAttribute("products", productService.findAvailable());
        }
        model.addAttribute("categories", categoryService.findAll());
        return "products/catalog";
    }

}
