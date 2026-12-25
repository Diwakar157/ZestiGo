package com.zestigo.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    private String id;

    @JsonBackReference("order-items")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @NotBlank
    @Size(max = 36)
    @Column(name = "food_item_id", nullable = false, length = 36)
    private String foodItemId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "price_at_purchase", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtPurchase;

    public OrderItem() {
    }

    public OrderItem(String id, Order order, String foodItemId, String itemName, Integer quantity, BigDecimal priceAtPurchase) {
        this.id = id;
        this.order = order;
        this.foodItemId = foodItemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public String getFoodItemId() { return foodItemId; }
    public void setFoodItemId(String foodItemId) { this.foodItemId = foodItemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }

    // Builder
    public static OrderItemBuilder builder() {
        return new OrderItemBuilder();
    }

    public static class OrderItemBuilder {
        private String id;
        private Order order;
        private String foodItemId;
        private String itemName;
        private Integer quantity;
        private BigDecimal priceAtPurchase;

        public OrderItemBuilder id(String id) { this.id = id; return this; }
        public OrderItemBuilder order(Order order) { this.order = order; return this; }
        public OrderItemBuilder foodItemId(String foodItemId) { this.foodItemId = foodItemId; return this; }
        public OrderItemBuilder itemName(String itemName) { this.itemName = itemName; return this; }
        public OrderItemBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public OrderItemBuilder priceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; return this; }

        public OrderItem build() {
            return new OrderItem(id, order, foodItemId, itemName, quantity, priceAtPurchase);
        }
    }
}
