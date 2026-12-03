package com.unipacifico._3market.service;

import com.unipacifico._3market.dto.CartDto;
import com.unipacifico._3market.dto.CartReportDto;
import com.unipacifico._3market.mapper.CartMapper;
import com.unipacifico._3market.mapper.CartReportMapper;
import com.unipacifico._3market.model.*;
import com.unipacifico._3market.repository.CartItemRepository;
import com.unipacifico._3market.repository.CartRepository;
import com.unipacifico._3market.repository.ProductRepository;
import com.unipacifico._3market.security.CustomUserDetails;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    // ── Métodos públicos (devuelven DTO, usados por controladores) ─────────────

    public CartDto getCart(String username) {
        User user = userService.findEntityByUsername(username);
        return CartMapper.toDto(getOrCreateCart(user));
    }

    public CartDto addItem(String username, Long productId, int quantity) {
        User user = userService.findEntityByUsername(username);
        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        if (!product.isActive() || product.getStock() < quantity) {
            throw new IllegalArgumentException("Stock insuficiente o producto no disponible");
        }

        cartItemRepository.findByCartAndProduct(cart, product).ifPresentOrElse(
                item -> item.setQuantity(item.getQuantity() + quantity),
                () -> cart.getItems().add(
                        CartItem.builder().cart(cart).product(product).quantity(quantity).build())
        );
        return CartMapper.toDto(cartRepository.save(cart));
    }

    public CartDto removeItem(String username, Long itemId) {
        User user = userService.findEntityByUsername(username);
        Cart cart = getOrCreateCart(user);
        cart.getItems().removeIf(item -> item.getId().equals(itemId));
        return CartMapper.toDto(cartRepository.save(cart));
    }

    public CartDto updateQuantity(String username, Long itemId, int quantity) {
        if (quantity <= 0) return removeItem(username, itemId);
        User user = userService.findEntityByUsername(username);
        Cart cart = getOrCreateCart(user);
        cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));
        return CartMapper.toDto(cartRepository.save(cart));
    }

    // ── Métodos de carrito por sesión (compradores sin cuenta) ─────────────────

    private static final String SESSION_CART_ID = "cartId";

    public CartDto getCart(HttpSession session) {
        return CartMapper.toDto(getOrCreateCart(session));
    }

    public CartDto addItem(HttpSession session, Long productId, int quantity) {
        Cart cart = getOrCreateCart(session);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        if (!product.isActive() || product.getStock() < quantity) {
            throw new IllegalArgumentException("Stock insuficiente o producto no disponible");
        }

        cartItemRepository.findByCartAndProduct(cart, product).ifPresentOrElse(
                item -> item.setQuantity(item.getQuantity() + quantity),
                () -> cart.getItems().add(
                        CartItem.builder().cart(cart).product(product).quantity(quantity).build())
        );
        return CartMapper.toDto(cartRepository.save(cart));
    }

    public CartDto removeItem(HttpSession session, Long itemId) {
        Cart cart = getOrCreateCart(session);
        cart.getItems().removeIf(item -> item.getId().equals(itemId));
        return CartMapper.toDto(cartRepository.save(cart));
    }

    public CartDto updateQuantity(HttpSession session, Long itemId, int quantity) {
        if (quantity <= 0) return removeItem(session, itemId);
        Cart cart = getOrCreateCart(session);
        cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));
        return CartMapper.toDto(cartRepository.save(cart));
    }

    /**
     * Arma el DTO intermedio (datos del comprador autenticado + productos
     * enumerados + subtotal, con el descuento del cupón si aplica) que se
     * envía al JasperReportService para generar el PDF de la factura.
     */
    @Transactional(readOnly = true)
    public CartReportDto getCartReportDto(HttpSession session, CustomUserDetails comprador, Coupon coupon) {
        Cart cart = getOrCreateCart(session);

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Tu carrito está vacío, agrega productos antes de comprar");
        }

        BigDecimal subtotal = calculateTotal(cart);
        BigDecimal descuento = coupon != null
                ? subtotal.multiply(BigDecimal.valueOf(coupon.getDiscountPercentage()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return CartReportMapper.toReportDto(cart, subtotal, comprador, coupon, descuento);
    }

    public void clearCart(HttpSession session) {
        Cart cart = getOrCreateCart(session);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    Cart getOrCreateCart(HttpSession session) {
        Long cartId = (Long) session.getAttribute(SESSION_CART_ID);
        if (cartId != null) {
            Optional<Cart> existing = cartRepository.findById(cartId);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        Cart cart = cartRepository.save(Cart.builder().build());
        session.setAttribute(SESSION_CART_ID, cart.getId());
        return cart;
    }

    // ── Métodos usados por OrderService y por el reporte del carrito ──────────

    Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() ->
                cartRepository.save(Cart.builder().user(user).build()));
    }

    public BigDecimal calculateTotal(Cart cart) {
        return cart.getItems().stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clearCart(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}

