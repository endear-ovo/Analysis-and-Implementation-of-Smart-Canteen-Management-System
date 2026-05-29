package com.ruoyi.canteen.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Date;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.canteen.domain.CanteenOrder;

public interface CanteenOrderMapper {
    List<CanteenOrder> selectOrderList(CanteenOrder order);
    CanteenOrder selectOrderById(Long id);
    CanteenOrder selectOrderByOrderNo(String orderNo);
    int insertOrder(CanteenOrder order);
    int updateOrder(CanteenOrder order);
    int updateOrderStatus(@Param("id") Long id, @Param("status") String status);
    List<CanteenOrder> selectOrdersByUserId(@Param("userId") Long userId, @Param("status") String status);
    List<CanteenOrder> selectOrdersByStatus(String status);
    List<CanteenOrder> selectOrdersByPhone(String phone);
    BigDecimal selectDailySales(@Param("date") Date date);
    List<CanteenOrder> selectSalesTrend(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    int countOrdersByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    int countIncompleteOrdersByUserId(Long userId);
}
