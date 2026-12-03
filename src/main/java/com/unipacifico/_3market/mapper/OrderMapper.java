package com.unipacifico._3market.mapper;

import com.unipacifico._3market.dto.OrderDto;
import com.unipacifico._3market.model.Order;
import com.unipacifico._3market.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    public static OrderDto toDto(Order order) {
        User user = order.getUser();
        return OrderDto.builder()
                .id(order.getId())
                .username(user.getUsername())
                .clientFullName(user.getApellido() != null ? user.getNombre() + " " + user.getApellido() : user.getNombre())
                .clientEmail(user.getEmail())
                .status(order.getStatus())
                .total(order.getTotal())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getItems().stream().map(OrderItemMapper::toDto).collect(Collectors.toList()))
                .payment(order.getPayment() != null ? PaymentMapper.toDto(order.getPayment()) : null)
                .build();
    }

    public static List<OrderDto> toDtoList(List<Order> orders) {
        return orders.stream().map(OrderMapper::toDto).collect(Collectors.toList());
    }
}
