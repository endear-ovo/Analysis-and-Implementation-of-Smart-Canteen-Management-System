package com.ruoyi.canteen.domain;

import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

public class CanteenMaterial extends BaseEntity {
    private Long id;
    private String name;
    private String unit;
    private BigDecimal unitPrice;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
