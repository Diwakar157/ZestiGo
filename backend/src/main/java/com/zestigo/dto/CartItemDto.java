package com.zestigo.dto;

import java.math.BigDecimal;

public class CartItemDto {
    private String foodItemId;
    private String restaurantId;
    private String restaurantName;
    private String name;
    private BigDecimal price;
    private Integer quantity;

    public CartItemDto() {
    }

    public CartItemDto(String foodItemId, String restaurantId, String restaurantName, String name, BigDecimal price, Integer quantity) {
        this.foodItemId = foodItemId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getFoodItemId() { return foodItemId; }
    public void setFoodItemId(String foodItemId) { this.foodItemId = foodItemId; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public static CartItemDtoBuilder builder() {
        return new CartItemDtoBuilder();
    }

    public static class CartItemDtoBuilder {
        private String foodItemId;
        private String restaurantId;
        private String restaurantName;
        private String name;
        private BigDecimal price;
        private Integer quantity;

        public CartItemDtoBuilder foodItemId(String foodItemId) { this.foodItemId = foodItemId; return this; }
        public CartItemDtoBuilder restaurantId(String restaurantId) { this.restaurantId = restaurantId; return this; }
        public CartItemDtoBuilder restaurantName(String restaurantName) { this.restaurantName = restaurantName; return this; }
        public CartItemDtoBuilder name(String name) { this.name = name; return this; }
        public CartItemDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public CartItemDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }

        public CartItemDto build() {
            return new CartItemDto(foodItemId, restaurantId, restaurantName, name, price, quantity);
        }
    }
}
