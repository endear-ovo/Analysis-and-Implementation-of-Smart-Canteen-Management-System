package com.ruoyi.web.controller.canteen;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.canteen.domain.CanteenOrder;
import com.ruoyi.canteen.service.ICanteenOrderService;
import com.ruoyi.canteen.websocket.CanteenWebSocketHandler;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

@RestController
@RequestMapping("/canteen/employee")
public class CanteenEmployeeController extends BaseController {

    @Autowired private ICanteenOrderService orderService;
    @Autowired private CanteenWebSocketHandler wsHandler;

    @GetMapping("/stats")
    public AjaxResult stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingCount", orderService.selectOrdersByStatus("accepted").size());
        stats.put("preparedCount", orderService.selectOrdersByStatus("prepared").size());
        stats.put("completedToday", 0); // 可扩展
        return success(stats);
    }

    @GetMapping("/order/pending")
    public TableDataInfo pendingOrders() {
        startPage();
        return getDataTable(orderService.selectOrdersByStatus("accepted"));
    }

    @GetMapping("/order/prepared")
    public TableDataInfo preparedOrders() {
        startPage();
        return getDataTable(orderService.selectOrdersByStatus("prepared"));
    }

    @GetMapping("/order/search")
    public TableDataInfo searchOrders(@RequestParam String phone) {
        startPage();
        return getDataTable(orderService.selectOrdersByPhone(phone));
    }

    @GetMapping("/order/all")
    public TableDataInfo allOrders() {
        startPage();
        return getDataTable(orderService.selectOrderList(null));
    }

    @GetMapping("/order/{id}")
    public AjaxResult orderDetail(@PathVariable Long id) {
        CanteenOrder order = orderService.selectOrderById(id);
        if (order == null) return error("订单不存在");
        order.setItems(orderService.selectItemsByOrderId(id));
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        return success(result);
    }

    @PostMapping("/order/prepare/{orderId}")
    public AjaxResult prepareOrder(@PathVariable Long orderId) {
        try {
            orderService.prepareOrder(orderId);
            CanteenOrder order = orderService.selectOrderById(orderId);
            // WebSocket 推送取餐通知给顾客
            Map<String, Object> notify = new HashMap<>();
            notify.put("orderId", order.getId());
            notify.put("orderNo", order.getOrderNo());
            notify.put("windowNo", order.getWindowNo());
            notify.put("pickupCode", order.getPickupCode());
            wsHandler.sendNotification(order.getUserId(), "pickup_notify", notify);
            return success(notify);
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/order/verify/{orderId}")
    public AjaxResult verifyPickup(@PathVariable Long orderId, @RequestBody Map<String, String> body) {
        try {
            String pickupCode = body.get("pickupCode");
            orderService.verifyPickup(orderId, pickupCode);
            CanteenOrder order = orderService.selectOrderById(orderId);
            // WebSocket 推送取餐完成通知给顾客
            Map<String, Object> notify = new HashMap<>();
            notify.put("orderId", order.getId());
            notify.put("orderNo", order.getOrderNo());
            notify.put("status", "completed");
            wsHandler.sendNotification(order.getUserId(), "order_completed", notify);
            return success();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }
}
