package com.ruoyi.canteen.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.canteen.domain.CanteenInventory;

public interface CanteenInventoryMapper {
    List<CanteenInventory> selectInventoryList(CanteenInventory inventory);
    CanteenInventory selectInventoryByMaterialId(Long materialId);
    int insertInventory(CanteenInventory inventory);
    int updateStock(@Param("materialId") Long materialId, @Param("delta") BigDecimal delta);
    int updateAlertThreshold(CanteenInventory inventory);
    List<CanteenInventory> selectLowStockList();
}
