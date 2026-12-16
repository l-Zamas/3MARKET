package com.unipacifico._3market.controller.web;

import com.unipacifico._3market.dto.OrderDto;
import com.unipacifico._3market.model.Coupon;
import com.unipacifico._3market.security.CustomUserDetails;
import com.unipacifico._3market.service.CartService;
import com.unipacifico._3market.service.CouponService;
import com.unipacifico._3market.service.JasperReportService;
import com.unipacifico._3market.service.OrderService;
import com.unipacifico._3market.service.PaymentService;
import com.unipacifico._3market.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderWebController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final CartService cartService;
    private final CouponService couponService;
    private final JasperReportService jasperReportService;


    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, @RequestParam(required = false) String error) {
        var cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cart", cart);
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "orders/checkout";
    }

    @PostMapping("/checkout")
    public ResponseEntity<byte[]> checkoutSubmit(
            @RequestParam(required = false) String cuponCodigo,
            @AuthenticationPrincipal CustomUserDetails principal,
            HttpSession session) {
        try {
            Coupon coupon = (cuponCodigo != null && !cuponCodigo.isBlank())
                ? couponService.validar(cuponCodigo)
                : null;

            var reportDto = cartService.getCartReportDto(session, principal, coupon);
            byte[] pdf = jasperReportService.generateCartPdf(reportDto);
            cartService.clearCart(session);

            if (coupon != null) {
                couponService.redimir(coupon);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(
                ContentDisposition.attachment().filename("factura.pdf").build());

            return ResponseEntity.ok().headers(headers).body(pdf);
        } catch (IllegalArgumentException | IllegalStateException e) {
            String location = "/orders/checkout?error="
                + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, location)
                .build();
        }
    }

    @PostMapping("/place")
    public String placeOrder(Authentication auth, RedirectAttributes attrs) {
        try {
            OrderDto order = orderService.createFromCart(auth.getName());
            return "redirect:/orders/" + order.getId() + "/confirm";
        } catch (Exception e) {
            attrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/{id}/confirm")
    public String confirmPage(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "orders/confirmation";
    }

    @PostMapping("/{id}/pay")
    public String processPayment(
            @PathVariable Long id,
            @RequestParam(defaultValue = "SIMULADO") String method,
            RedirectAttributes attrs) {
        try {
            paymentService.processPayment(id, method);
            attrs.addFlashAttribute("success", "¡Pago procesado exitosamente!");
        } catch (Exception e) {
            attrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id + "/confirm";
    }

    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        model.addAttribute("orders", orderService.findByUsername(auth.getName()));
        return "orders/history";
    }
}

