package com.zestigo.mapper;

import com.zestigo.dto.CartItemDto;
import com.zestigo.dto.OrderDto;
import com.zestigo.entity.Order;

import java.util.stream.Collectors;

public class OrderMapper {
    public static OrderDto toDto(Order order) {
        if (order == null) return null;
        return OrderDto.builder()
                .id(order.getId())
                .items(order.getItems().stream()
                        .map(item -> CartItemDto.builder()
                                .foodItemId(item.getFoodItemId())
                                .restaurantId(order.getRestaurantId())
                                .restaurantName(order.getRestaurantName())
                                .name(item.getItemName())
                                .price(item.getPriceAtPurchase())
                                .quantity(item.getQuantity())
                                .build())
                        .collect(Collectors.toList()))
                .total(order.getTotalAmount())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .createdAt(order.getCreatedAt() != null ? order.getCreatedAt().toString() : null)
                .restaurantId(order.getRestaurantId())
                .restaurantName(order.getRestaurantName())
                .address(order.getAddress())
                .paymentMethod(order.getPayment() != null && order.getPayment().getPaymentMethod() != null
                        ? order.getPayment().getPaymentMethod().name() : null)
                .paymentStatus(order.getPayment() != null && order.getPayment().getPaymentStatus() != null
                        ? order.getPayment().getPaymentStatus().name() : null)
                .build();
    }
}
