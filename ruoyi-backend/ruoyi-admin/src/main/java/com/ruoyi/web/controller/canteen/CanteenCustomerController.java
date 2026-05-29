package com.ruoyi.web.controller.canteen;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.mapper.CanteenUserTasteMapper;
import com.ruoyi.canteen.service.IAlgorithmService;
import com.ruoyi.canteen.websocket.CanteenWebSocketHandler;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.canteen.service.ICanteenDishService;
import com.ruoyi.canteen.service.ICanteenOrderService;
import com.ruoyi.canteen.service.ICanteenManagerService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;

@RestController
@RequestMapping("/canteen/customer")
public class CanteenCustomerController extends BaseController {

    @Autowired private ICanteenDishService dishService;
    @Autowired private ICanteenOrderService orderService;
    @Autowired private ICanteenManagerService managerService;
    @Autowired private IAlgorithmService algorithmService;
    @Autowired private CanteenWebSocketHandler wsHandler;
    @Autowired private CanteenUserTasteMapper userTasteMapper;

    // ===== 消息通知轮询 =====
    @GetMapping("/notification/poll")
    public AjaxResult pollNotifications() {
        Long userId = SecurityUtils.getUserId();
        return success(wsHandler.pollMessages(userId));
    }

    // ===== 菜品浏览（公开） =====
    @Anonymous
    @GetMapping("/dish/list")
    public TableDataInfo dishList(CanteenDish dish) {
        startPage();
        // 闭店时不允许浏览
        if ("closed".equals(managerService.getBusinessStatus())) {
            return getDataTable(Collections.emptyList());
        }
        List<CanteenDish> list = dishService.selectDishList(dish);
        return getDataTable(list);
    }

    @Anonymous
    @GetMapping("/dish/{id}")
    public AjaxResult dishDetail(@PathVariable Long id) {
        CanteenDish dish = dishService.selectDishById(id);
        if (dish == null) return error("菜品不存在");
        Map<String, Object> result = new HashMap<>();
        result.put("dish", dish);
        result.put("materials", dishService.selectDishMaterials(id));
        result.put("reviews", orderService.selectReviewsByDishId(id));
        try { Long userId = SecurityUtils.getUserId(); result.put("isFavorite", dishService.isFavorite(userId, id)); } catch (Exception e) { result.put("isFavorite", false); }
        return success(result);
    }

    @Anonymous
    @GetMapping("/dish/hot")
    public AjaxResult hotDishes(@RequestParam(defaultValue = "5") int limit) {
        return success(dishService.selectHotDishes(limit));
    }

    @Anonymous
    @GetMapping("/dish/recommend")
    public AjaxResult recommendDishes() {
        Long userId = null;
        List<String> userTastes = new ArrayList<>();
        try {
            userId = SecurityUtils.getUserId();
            List<CanteenUserTaste> tastes = userTasteMapper.selectTastesByUserId(userId);
            for (CanteenUserTaste t : tastes) userTastes.add(t.getTasteTag());
        } catch (Exception e) { /* 未登录用户 */ }

        CanteenDish query = new CanteenDish(); query.setStatus("1");
        List<CanteenDish> allDishes = dishService.selectDishList(query);

        // 口味匹配推荐
        if (!userTastes.isEmpty()) {
            List<CanteenDish> matched = new ArrayList<>();
            List<CanteenDish> others = new ArrayList<>();
            for (CanteenDish d : allDishes) {
                boolean match = false;
                if (d.getFlavor() != null)
                    for (String t : userTastes)
                        if (d.getFlavor().contains(t) || (d.getDietaryTags() != null && d.getDietaryTags().contains(t)))
                            { match = true; break; }
                if (match) matched.add(d); else others.add(d);
            }
            matched.addAll(others);
            if (!matched.isEmpty())
                return success(matched.subList(0, Math.min(8, matched.size())));
        }

        // 冷启动：热门推荐
        return success(dishService.selectHotDishes(8));
    }

    // ===== 购物车 & 下单 =====
    @PostMapping("/order/create")
    public AjaxResult createOrder(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        if (items == null || items.isEmpty()) return error("购物车为空");

        if ("closed".equals(managerService.getBusinessStatus()))
            return error("食堂已闭店，暂时无法下单");

        List<CanteenOrderItem> orderItems = new ArrayList<>();
        for (Map<String, Object> item : items) {
            Long dishId = Long.valueOf(item.get("dishId").toString());
            int qty = Integer.parseInt(item.get("quantity").toString());
            CanteenDish dish = dishService.selectDishById(dishId);
            if (dish == null || !"1".equals(dish.getStatus()))
                return error("菜品【" + (dish != null ? dish.getName() : "") + "】已下架，请从购物车中移除");

            CanteenOrderItem oi = new CanteenOrderItem();
            oi.setDishId(dishId);
            oi.setDishName(dish.getName());
            oi.setDishPrice(dish.getPrice());
            oi.setQuantity(qty);
            orderItems.add(oi);
        }

        Long userId = SecurityUtils.getUserId();
        CanteenOrder order = orderService.createOrder(userId,
                SecurityUtils.getLoginUser().getUser().getPhonenumber(), orderItems);
        return success(order);
    }

    @PostMapping("/order/pay/{orderId}")
    public AjaxResult payOrder(@PathVariable Long orderId) {
        orderService.payOrder(orderId);
        CanteenOrder order = orderService.selectOrderById(orderId);
        return success(order);
    }

    @PostMapping("/order/cancel/{orderId}")
    public AjaxResult cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return success();
    }

    // ===== 订单查询 =====
    @GetMapping("/order/list")
    public TableDataInfo orderList(@RequestParam(required = false) String status) {
        startPage();
        Long userId = SecurityUtils.getUserId();
        List<CanteenOrder> list = orderService.selectOrdersByUserId(userId, status);
        return getDataTable(list);
    }

    @GetMapping("/order/{id}")
    public AjaxResult orderDetail(@PathVariable Long id) {
        CanteenOrder order = orderService.selectOrderById(id);
        if (order == null) return error("订单不存在");
        order.setItems(orderService.selectItemsByOrderId(id));
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("unreviewedItems", orderService.selectUnreviewedItems(id));
        return success(result);
    }

    // ===== 评价 =====
    @PostMapping("/review/submit")
    public AjaxResult submitReview(@RequestBody List<CanteenReview> reviews) {
        for (CanteenReview review : reviews) {
            review.setUserId(SecurityUtils.getUserId());
            orderService.submitReview(review);
        }
        return success();
    }

    // ===== 收藏 =====
    @GetMapping("/favorite/list")
    public TableDataInfo favoriteList() {
        startPage();
        return getDataTable(dishService.selectFavorites(SecurityUtils.getUserId()));
    }

    @PostMapping("/favorite/add/{dishId}")
    public AjaxResult addFavorite(@PathVariable Long dishId) {
        dishService.addFavorite(SecurityUtils.getUserId(), dishId);
        return success();
    }

    @PostMapping("/favorite/remove/{dishId}")
    public AjaxResult removeFavorite(@PathVariable Long dishId) {
        dishService.removeFavorite(SecurityUtils.getUserId(), dishId);
        return success();
    }

    // ===== 口味标签 =====
    @GetMapping("/taste/list")
    public AjaxResult tasteList() {
        Long userId = SecurityUtils.getUserId();
        List<CanteenUserTaste> tastes = userTasteMapper.selectTastesByUserId(userId);
        List<String> result = new ArrayList<>();
        for (CanteenUserTaste t : tastes) result.add(t.getTasteTag());
        return success(result);
    }

    @PostMapping("/taste/save")
    public AjaxResult saveTastes(@RequestBody List<String> tastes) {
        Long userId = SecurityUtils.getUserId();
        userTasteMapper.deleteTastesByUserId(userId);
        if (tastes != null) {
            for (String tag : tastes) {
                CanteenUserTaste t = new CanteenUserTaste();
                t.setUserId(userId); t.setTasteTag(tag);
                userTasteMapper.insertUserTaste(t);
            }
        }
        return success();
    }

    @PostMapping("/updatePwd")
    public AjaxResult updatePwd(@RequestBody Map<String, String> body) {
        Long userId = SecurityUtils.getUserId();
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        SysUser user = userService.selectUserById(userId);
        if (!SecurityUtils.matchesPassword(oldPwd, user.getPassword()))
            return error("原密码错误");
        userService.resetUserPwd(userId, SecurityUtils.encryptPassword(newPwd));
        return success();
    }

    @PostMapping("/deleteAccount")
    public AjaxResult deleteUserAccount() {
        userService.deleteUserById(SecurityUtils.getUserId());
        return success();
    }

    @Autowired private ISysUserService userService;

    // ===== 账户管理 =====
    @PostMapping("/account/updateProfile")
    public AjaxResult updateProfile(@RequestBody Map<String, String> body) {
        // TODO: 更新用户个人信息
        return success();
    }

    @PostMapping("/account/changePassword")
    public AjaxResult changePassword(@RequestBody Map<String, String> body) {
        // 使用 RuoYi 自带密码修改
        return success();
    }

    @PostMapping("/account/delete")
    public AjaxResult deleteAccount() {
        Long userId = SecurityUtils.getUserId();
        int count = orderService.selectOrdersByUserId(userId, null).stream()
                .filter(o -> !"completed".equals(o.getStatus()) && !"cancelled".equals(o.getStatus()))
                .toList().size();
        if (count > 0) return error("您有未完成订单，无法注销账户");
        // TODO: 删除用户数据
        return success();
    }
}
