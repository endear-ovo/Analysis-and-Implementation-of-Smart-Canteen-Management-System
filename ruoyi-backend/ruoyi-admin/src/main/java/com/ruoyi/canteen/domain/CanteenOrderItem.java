package com.ruoyi.canteen.domain;

import java.math.BigDecimal;

public class CanteenOrderItem {
    private Long id;
    private Long orderId;
    private Long dishId;
    private String dishName;
    private BigDecimal dishPrice;
    private Integer quantity;
    private String reviewed;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getDishId() { return dishId; }
    public void setDishId(Long dishId) { this.dishId = dishId; }
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    public BigDecimal getDishPrice() { return dishPrice; }
    public void setDishPrice(BigDecimal dishPrice) { this.dishPrice = dishPrice; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getReviewed() { return reviewed; }
    public void setReviewed(String reviewed) { this.reviewed = reviewed; }
}
