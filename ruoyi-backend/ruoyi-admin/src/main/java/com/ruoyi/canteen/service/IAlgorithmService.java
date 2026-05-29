package com.ruoyi.canteen.service;

import java.util.*;

public interface IAlgorithmService {
    List<Long> getRecommendedDishIds(Long userId, List<Map<String, Object>> allDishes, List<Map<String, Object>> recentOrders);
    List<Map<String, Object>> predictSales(List<Map<String, Object>> history, int days);
}
