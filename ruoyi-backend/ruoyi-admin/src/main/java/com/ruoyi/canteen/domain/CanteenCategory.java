package com.ruoyi.canteen.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class CanteenCategory extends BaseEntity {
    private Long id;
    private String name;
    private Integer sortOrder;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
