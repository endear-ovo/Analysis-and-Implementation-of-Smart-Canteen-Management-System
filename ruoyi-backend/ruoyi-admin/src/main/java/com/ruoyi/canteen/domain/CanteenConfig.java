package com.ruoyi.canteen.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class CanteenConfig extends BaseEntity {
    private Long id;
    private String configKey;
    private String configValue;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public String getConfigValue() { return configValue; }
    public void setConfigValue(String configValue) { this.configValue = configValue; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
