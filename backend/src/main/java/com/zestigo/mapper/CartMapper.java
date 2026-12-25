package com.zestigo.mapper;

import com.zestigo.dto.CartItemDto;
import com.zestigo.entity.CartItem;

public class CartMapper {
    public static CartItemDto toDto(CartItem item) {
        if (item == null) return null;
        return CartItemDto.builder()
                .foodItemId(item.getFoodItemId())
                .restaurantId(item.getRestaurantId())
                .restaurantName(item.getRestaurantName())
                .name(item.getItemName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .build();
    }
}
