package com.ruoyi.canteen.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.canteen.domain.CanteenConfig;

public interface CanteenConfigMapper {
    CanteenConfig selectConfigByKey(@Param("configKey") String configKey);
    int updateConfigValue(CanteenConfig config);
}
