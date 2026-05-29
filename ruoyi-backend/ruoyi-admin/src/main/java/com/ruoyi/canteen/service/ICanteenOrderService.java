package com.ruoyi.canteen.service;

import java.util.List;
import com.ruoyi.canteen.domain.*;

public interface ICanteenOrderService {
    // 订单
    List<CanteenOrder> selectOrderList(CanteenOrder order);
    CanteenOrder selectOrderById(Long id);
    CanteenOrder selectOrderByOrderNo(String orderNo);
    CanteenOrder createOrder(Long userId, String userPhone, List<CanteenOrderItem> items);
    int payOrder(Long orderId);
    int cancelOrder(Long orderId);
    List<CanteenOrder> selectOrdersByUserId(Long userId, String status);
    List<CanteenOrder> selectOrdersByStatus(String status);
    List<CanteenOrder> selectOrdersByPhone(String phone);

    // 出餐 & 取餐验证
    int prepareOrder(Long orderId);
    int verifyPickup(Long orderId, String pickupCode);

    // 评价
    List<CanteenReview> selectReviewsByDishId(Long dishId);
    int submitReview(CanteenReview review);
    List<CanteenOrderItem> selectUnreviewedItems(Long orderId);
    List<CanteenOrderItem> selectItemsByOrderId(Long orderId);
}
