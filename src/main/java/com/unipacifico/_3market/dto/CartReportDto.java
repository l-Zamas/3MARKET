package com.unipacifico._3market.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartReportDto {
    private String cliente;
    private String identificacion;
    private String telefono;
    private String direccion;
    private String email;
    private String numeroFactura;
    private String fechaEmision;
    private List<CartItemReportDto> items;
    private String descuentoAplicado;
    private String totalAPagar;
}

