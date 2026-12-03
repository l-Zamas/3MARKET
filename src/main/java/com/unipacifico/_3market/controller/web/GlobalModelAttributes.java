package com.unipacifico._3market.controller.web;

import com.unipacifico._3market.dto.UserDto;
import com.unipacifico._3market.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.unipacifico._3market.controller.web")
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UserService userService;

    @ModelAttribute("usuarioLogueado")
    public UserDto usuarioLogueado() {
        return userService.getUsersAuthention().orElse(null);
    }
}
