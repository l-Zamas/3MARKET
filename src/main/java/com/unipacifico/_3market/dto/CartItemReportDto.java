package com.unipacifico._3market.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemReportDto {
    private String id_producto;
    private String producto;
    private String cantidad_producto;
    private String precio_producto;
    private String total_producto;
}

