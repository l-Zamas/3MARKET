package com.unipacifico._3market.mapper;

import com.unipacifico._3market.dto.CartItemReportDto;
import com.unipacifico._3market.dto.CartReportDto;
import com.unipacifico._3market.model.Cart;
import com.unipacifico._3market.model.CartItem;
import com.unipacifico._3market.model.Coupon;
import com.unipacifico._3market.security.CustomUserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartReportMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TICKET_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public static CartReportDto toReportDto(Cart cart, BigDecimal subtotal, CustomUserDetails comprador,
                                     Coupon coupon, BigDecimal descuento) {
        List<CartItemReportDto> filas = new ArrayList<>();

        int numero = 1;
        for (CartItem item : cart.getItems()) {
            BigDecimal precioUnitario = item.getProduct().getPrice();
            BigDecimal totalLinea = precioUnitario.multiply(BigDecimal.valueOf(item.getQuantity()));

            filas.add(CartItemReportDto.builder()
                    .id_producto(String.valueOf(numero++))
                    .producto(item.getProduct().getName())
                    .cantidad_producto(String.valueOf(item.getQuantity()))
                    .precio_producto(formatMoney(precioUnitario))
                    .total_producto(formatMoney(totalLinea))
                    .build());
        }

        BigDecimal total = coupon != null ? subtotal.subtract(descuento) : subtotal;
        String descuentoAplicado = coupon != null
                ? "Cupón " + coupon.getCode() + " (-" + coupon.getDiscountPercentage() + "%): -" + formatMoney(descuento)
                : "";

        return CartReportDto.builder()
                .cliente(comprador.getNombreCompleto())
                .identificacion(comprador.getIdentificacion())
                .telefono(comprador.getTelefono())
                .direccion(comprador.getDireccion())
                .email(comprador.getEmail())
                .numeroFactura(generarNumeroFactura(cart))
                .fechaEmision(LocalDate.now().format(DATE_FORMATTER))
                .items(filas)
                .descuentoAplicado(descuentoAplicado)
                .totalAPagar(formatMoney(total))
                .build();
    }

    /**
     * Número de factura generado al vuelo solo para el PDF (no hay todavía
     * una tabla de facturas/pedidos persistida detrás de este botón
     * "Imprimir factura"). Si más adelante el carrito termina en un Order
     * real, conviene reemplazar esto por el número/ID de esa orden.
     */
    private static String generarNumeroFactura(Cart cart) {
        String sufijoCarrito = cart.getId() != null ? String.valueOf(cart.getId()) : "0";
        String timestamp = LocalDateTime.now().format(TICKET_FORMATTER);
        return "FAC-" + sufijoCarrito + "-" + timestamp;
    }

    private static String formatMoney(BigDecimal value) {
        return "$ " + String.format(Locale.US, "%,.2f", value);
    }
}

