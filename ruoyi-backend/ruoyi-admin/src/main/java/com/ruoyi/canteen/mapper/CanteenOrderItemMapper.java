package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenOrderItem;

public interface CanteenOrderItemMapper {
    List<CanteenOrderItem> selectItemsByOrderId(Long orderId);
    int insertOrderItem(CanteenOrderItem item);
    int updateReviewed(@org.apache.ibatis.annotations.Param("id") Long id, @org.apache.ibatis.annotations.Param("reviewed") String reviewed);
    List<CanteenOrderItem> selectUnreviewedItemsByOrderId(Long orderId);
}
