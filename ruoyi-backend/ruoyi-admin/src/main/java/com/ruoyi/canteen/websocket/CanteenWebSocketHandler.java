package com.ruoyi.canteen.websocket;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class CanteenWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(CanteenWebSocketHandler.class);
    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    // 消息存储: userId → list of messages
    private static final Map<Long, List<Map<String, Object>>> messageStore = new ConcurrentHashMap<>();
    private static final int MAX_STORED_MESSAGES = 100;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = getUserId(session);
        if (userId != null) {
            userSessions.put(userId, session);
            log.info("WebSocket连接: userId={}", userId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 客户端可发送心跳，暂不处理
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = getUserId(session);
        if (userId != null) {
            userSessions.remove(userId);
            log.info("WebSocket断开: userId={}", userId);
        }
    }

    /** 向指定用户推送通知 */
    public void sendNotification(Long userId, String type, Object data) {
        // 存储消息（供轮询获取）
        Map<String, Object> msg = new java.util.HashMap<>();
        msg.put("type", type);
        msg.put("data", data);
        msg.put("timestamp", System.currentTimeMillis());
        messageStore.computeIfAbsent(userId, k -> Collections.synchronizedList(new ArrayList<>())).add(msg);
        // 限制存储数量
        List<Map<String, Object>> list = messageStore.get(userId);
        while (list.size() > MAX_STORED_MESSAGES) list.remove(0);

        // WebSocket实时推送
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(msg)));
            } catch (IOException e) {
                log.error("推送通知失败: {}", e.getMessage());
            }
        }
    }

    /** 获取用户的通知消息(轮询) */
    public List<Map<String, Object>> pollMessages(Long userId) {
        List<Map<String, Object>> list = messageStore.remove(userId);
        return list != null ? list : Collections.emptyList();
    }

    /** 推送给所有在线用户 */
    public void broadcast(String type, Object data) {
        for (Map.Entry<Long, WebSocketSession> entry : userSessions.entrySet()) {
            sendNotification(entry.getKey(), type, data);
        }
    }

    private Long getUserId(WebSocketSession session) {
        String query = session.getUri() != null ? session.getUri().getQuery() : "";
        if (query != null && query.contains("userId=")) {
            try {
                return Long.parseLong(query.replaceAll(".*userId=([0-9]+).*", "$1"));
            } catch (NumberFormatException e) {}
        }
        return null;
    }
}
