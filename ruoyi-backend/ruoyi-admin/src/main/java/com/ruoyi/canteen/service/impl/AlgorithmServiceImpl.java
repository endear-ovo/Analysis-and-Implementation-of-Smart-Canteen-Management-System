package com.ruoyi.canteen.service.impl;

import java.util.*;
import com.ruoyi.canteen.service.IAlgorithmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AlgorithmServiceImpl implements IAlgorithmService {

    private static final Logger log = LoggerFactory.getLogger(AlgorithmServiceImpl.class);
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${canteen.algorithm.url:http://localhost:5000}")
    private String algorithmUrl;

    @Override
    public List<Long> getRecommendedDishIds(Long userId, List<Map<String, Object>> allDishes,
                                            List<Map<String, Object>> recentOrders) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("user_id", userId);
            body.put("dishes", allDishes);
            body.put("orders", recentOrders);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    algorithmUrl + "/api/recommend", request, Map.class);

            if (response.getBody() != null && (int) response.getBody().get("code") == 200) {
                @SuppressWarnings("unchecked")
                List<Integer> ids = (List<Integer>) response.getBody().get("data");
                List<Long> result = new ArrayList<>();
                for (Integer id : ids) result.add(id.longValue());
                return result;
            }
        } catch (Exception e) {
            log.warn("算法服务调用失败，使用热门推荐: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> predictSales(List<Map<String, Object>> history, int days) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("history", history);
            body.put("days", days);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    algorithmUrl + "/api/predict", request, Map.class);

            if (response.getBody() != null && (int) response.getBody().get("code") == 200) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                return (List<Map<String, Object>>) data.get("predictions");
            }
        } catch (Exception e) {
            log.warn("预测服务调用失败: {}", e.getMessage());
        }
        return Collections.emptyList();
    }
}
