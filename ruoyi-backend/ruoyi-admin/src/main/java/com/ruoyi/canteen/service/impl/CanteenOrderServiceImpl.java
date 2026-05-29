package com.ruoyi.canteen.service.impl;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.mapper.*;
import com.ruoyi.canteen.service.ICanteenOrderService;
import com.ruoyi.common.exception.ServiceException;

@Service
public class CanteenOrderServiceImpl implements ICanteenOrderService {

    @Autowired private CanteenOrderMapper orderMapper;
    @Autowired private CanteenOrderItemMapper orderItemMapper;
    @Autowired private CanteenWindowMapper windowMapper;
    @Autowired private CanteenDishMapper dishMapper;
    @Autowired private CanteenDishMaterialMapper dishMaterialMapper;
    @Autowired private CanteenInventoryMapper inventoryMapper;
    @Autowired private CanteenReviewMapper reviewMapper;

    @Override public List<CanteenOrder> selectOrderList(CanteenOrder order) { return orderMapper.selectOrderList(order); }
    @Override public CanteenOrder selectOrderById(Long id) { return orderMapper.selectOrderById(id); }
    @Override public CanteenOrder selectOrderByOrderNo(String orderNo) { return orderMapper.selectOrderByOrderNo(orderNo); }
    @Override public List<CanteenOrder> selectOrdersByUserId(Long userId, String status) { return orderMapper.selectOrdersByUserId(userId, status); }
    @Override public List<CanteenOrder> selectOrdersByStatus(String status) { return orderMapper.selectOrdersByStatus(status); }
    @Override public List<CanteenOrder> selectOrdersByPhone(String phone) { return orderMapper.selectOrdersByPhone(phone); }

    @Override
    @Transactional
    public CanteenOrder createOrder(Long userId, String userPhone, List<CanteenOrderItem> items) {
        String orderNo = "C" + System.currentTimeMillis();
        BigDecimal total = items.stream()
                .map(i -> i.getDishPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CanteenOrder order = new CanteenOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setUserPhone(userPhone);
        order.setTotalPrice(total);
        order.setStatus("pending_payment");
        orderMapper.insertOrder(order);

        for (CanteenOrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insertOrderItem(item);
        }
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional
    public int payOrder(Long orderId) {
        CanteenOrder order = orderMapper.selectOrderById(orderId);
        if (order == null) throw new ServiceException("订单不存在");
        if (!"pending_payment".equals(order.getStatus())) throw new ServiceException("订单状态异常，无法支付");
        order.setStatus("accepted");
        order.setPayTime(new Date());
        order.setPickupCode(generatePickupCode());
        return orderMapper.updateOrder(order);
    }

    @Override
    @Transactional
    public int cancelOrder(Long orderId) {
        CanteenOrder order = orderMapper.selectOrderById(orderId);
        if (order == null) throw new ServiceException("订单不存在");
        if (!"pending_payment".equals(order.getStatus())) throw new ServiceException("订单已出餐，无法取消");
        order.setStatus("cancelled");
        order.setCancelTime(new Date());
        return orderMapper.updateOrder(order);
    }

    @Override
    @Transactional
    public int prepareOrder(Long orderId) {
        CanteenOrder order = orderMapper.selectOrderById(orderId);
        if (order == null) throw new ServiceException("订单不存在");
        if (!"accepted".equals(order.getStatus())) throw new ServiceException("订单状态异常");

        // 窗口负载均衡：选择剩余容量最大的窗口
        CanteenWindow window = windowMapper.selectWindowWithMaxCapacity();
        if (window == null) throw new ServiceException("所有窗口已满负载，请稍后再试");

        // 库存检查与扣减
        List<CanteenOrderItem> items = orderItemMapper.selectItemsByOrderId(orderId);
        for (CanteenOrderItem item : items) {
            List<CanteenDishMaterial> materials = dishMaterialMapper.selectDishMaterialsByDishId(item.getDishId());
            for (CanteenDishMaterial dm : materials) {
                CanteenInventory inv = inventoryMapper.selectInventoryByMaterialId(dm.getMaterialId());
                BigDecimal need = dm.getQuantity().multiply(BigDecimal.valueOf(item.getQuantity()));
                if (inv == null || inv.getStock().compareTo(need) < 0)
                    throw new ServiceException("原料" + (inv != null ? inv.getMaterialName() : "") + "库存不足，无法出餐");
                inventoryMapper.updateStock(dm.getMaterialId(), need.negate());
            }
            // 更新菜品销量
            dishMapper.updateDishSales(item.getDishId(), item.getQuantity());
        }

        // 分配窗口并更新订单
        windowMapper.incrementLoad(window.getId());
        order.setStatus("prepared");
        order.setWindowId(window.getId());
        order.setPrepareTime(new Date());
        // 确保取餐码存在（支付时已生成，此处兜底）
        if (order.getPickupCode() == null || order.getPickupCode().isEmpty()) {
            order.setPickupCode(generatePickupCode());
        }
        return orderMapper.updateOrder(order);
    }

    @Override
    public int verifyPickup(Long orderId, String pickupCode) {
        CanteenOrder order = orderMapper.selectOrderById(orderId);
        if (order == null) throw new ServiceException("订单不存在");
        if (pickupCode == null || !pickupCode.equals(order.getPickupCode()))
            throw new ServiceException("取餐码错误，请重新输入");
        order.setStatus("completed");
        order.setCompleteTime(new Date());
        // 释放窗口负载
        if (order.getWindowId() != null) windowMapper.decrementLoad(order.getWindowId());
        return orderMapper.updateOrder(order);
    }

    @Override public List<CanteenReview> selectReviewsByDishId(Long dishId) { return reviewMapper.selectReviewsByDishId(dishId); }

    @Override
    @Transactional
    public int submitReview(CanteenReview review) {
        int rows = reviewMapper.insertReview(review);
        orderItemMapper.updateReviewed(review.getOrderItemId(), "1");
        dishMapper.updateDishRating(review.getDishId());
        return rows;
    }

    @Override
    public List<CanteenOrderItem> selectUnreviewedItems(Long orderId) {
        List<CanteenOrderItem> items = orderItemMapper.selectItemsByOrderId(orderId);
        List<CanteenOrderItem> unreviewed = new ArrayList<>();
        for (CanteenOrderItem item : items) {
            if (!"1".equals(item.getReviewed())) unreviewed.add(item);
        }
        return unreviewed;
    }

    @Override
    public List<CanteenOrderItem> selectItemsByOrderId(Long orderId) {
        return orderItemMapper.selectItemsByOrderId(orderId);
    }

    private String generatePickupCode() { return String.format("%06d", new Random().nextInt(1000000)); }
}
