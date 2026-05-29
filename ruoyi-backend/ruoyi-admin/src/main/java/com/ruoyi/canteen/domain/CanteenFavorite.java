package com.ruoyi.canteen.domain;

import java.util.Date;

public class CanteenFavorite {
    private Long id;
    private Long userId;
    private Long dishId;
    private Date createTime;
    private String dishName;
    private String dishImage;
    private java.math.BigDecimal dishPrice;
    private Double dishRating;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getDishId() { return dishId; }
    public void setDishId(Long dishId) { this.dishId = dishId; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    public String getDishImage() { return dishImage; }
    public void setDishImage(String dishImage) { this.dishImage = dishImage; }
    public java.math.BigDecimal getDishPrice() { return dishPrice; }
    public void setDishPrice(java.math.BigDecimal dishPrice) { this.dishPrice = dishPrice; }
    public Double getDishRating() { return dishRating; }
    public void setDishRating(Double dishRating) { this.dishRating = dishRating; }
}
