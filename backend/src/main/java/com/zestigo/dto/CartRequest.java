package com.zestigo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class CartRequest {

    @NotBlank(message = "Item ID is required")
    private String foodItemId;

    private String restaurantId;

    private String restaurantName;

    @NotBlank(message = "Item name is required")
    private String name;

    @NotNull(message = "Item price is required")
    @Positive(message = "Item price must be positive")
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public CartRequest() {
    }

    public CartRequest(String foodItemId, String restaurantId, String restaurantName, String name, BigDecimal price, Integer quantity) {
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

    public static CartRequestBuilder builder() {
        return new CartRequestBuilder();
    }

    public static class CartRequestBuilder {
        private String foodItemId;
        private String restaurantId;
        private String restaurantName;
        private String name;
        private BigDecimal price;
        private Integer quantity;

        public CartRequestBuilder foodItemId(String foodItemId) { this.foodItemId = foodItemId; return this; }
        public CartRequestBuilder restaurantId(String restaurantId) { this.restaurantId = restaurantId; return this; }
        public CartRequestBuilder restaurantName(String restaurantName) { this.restaurantName = restaurantName; return this; }
        public CartRequestBuilder name(String name) { this.name = name; return this; }
        public CartRequestBuilder price(BigDecimal price) { this.price = price; return this; }
        public CartRequestBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }

        public CartRequest build() {
            return new CartRequest(foodItemId, restaurantId, restaurantName, name, price, quantity);
        }
    }
}
