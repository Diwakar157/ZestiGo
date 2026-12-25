package com.zestigo.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_items", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"cart_id", "food_item_id"})
})
public class CartItem {

    @Id
    private String id;

    @JsonBackReference("cart-items")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @NotBlank
    @Size(max = 36)
    @Column(name = "food_item_id", nullable = false, length = 36)
    private String foodItemId;

    @Size(max = 36)
    @Column(name = "restaurant_id", length = 36)
    private String restaurantId;

    @Size(max = 100)
    @Column(name = "restaurant_name", length = 100)
    private String restaurantName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer quantity;

    public CartItem() {
    }

    public CartItem(String id, Cart cart, String foodItemId, String restaurantId, String restaurantName, String itemName, BigDecimal price, Integer quantity) {
        this.id = id;
        this.cart = cart;
        this.foodItemId = foodItemId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.itemName = itemName;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }

    public String getFoodItemId() { return foodItemId; }
    public void setFoodItemId(String foodItemId) { this.foodItemId = foodItemId; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    // Builder
    public static CartItemBuilder builder() {
        return new CartItemBuilder();
    }

    public static class CartItemBuilder {
        private String id;
        private Cart cart;
        private String foodItemId;
        private String restaurantId;
        private String restaurantName;
        private String itemName;
        private BigDecimal price;
        private Integer quantity;

        public CartItemBuilder id(String id) { this.id = id; return this; }
        public CartItemBuilder cart(Cart cart) { this.cart = cart; return this; }
        public CartItemBuilder foodItemId(String foodItemId) { this.foodItemId = foodItemId; return this; }
        public CartItemBuilder restaurantId(String restaurantId) { this.restaurantId = restaurantId; return this; }
        public CartItemBuilder restaurantName(String restaurantName) { this.restaurantName = restaurantName; return this; }
        public CartItemBuilder itemName(String itemName) { this.itemName = itemName; return this; }
        public CartItemBuilder price(BigDecimal price) { this.price = price; return this; }
        public CartItemBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }

        public CartItem build() {
            return new CartItem(id, cart, foodItemId, restaurantId, restaurantName, itemName, price, quantity);
        }
    }
}
