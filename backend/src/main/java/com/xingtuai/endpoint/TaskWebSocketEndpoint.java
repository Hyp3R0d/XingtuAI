package com.xingtuai.endpoint;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint("/ws/task/{userId}")
@Component
public class TaskWebSocketEndpoint {
    
    private static CopyOnWriteArraySet<TaskWebSocketEndpoint> webSocketSet = new CopyOnWriteArraySet<>();
    private Session session;
    private Long userId;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        this.session = session;
        this.userId = userId;
        webSocketSet.add(this);
        System.out.println("用户 " + userId + " 连接成功，当前连接数：" + webSocketSet.size());
    }
    
    @OnClose
    public void onClose() {
        webSocketSet.remove(this);
        System.out.println("用户 " + userId + " 断开连接，当前连接数：" + webSocketSet.size());
    }
    
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("来自用户 " + userId + " 的消息：" + message);
    }
    
    @OnError
    public void onError(Session session, Throwable error) {
        System.out.println("用户 " + userId + " 发生错误：" + error.getMessage());
        error.printStackTrace();
    }
    
    public void sendMessage(TaskUpdateMessage message) throws IOException {
        try {
            if (this.session.isOpen() && this.userId.equals(message.getUserId())) {
                this.session.getBasicRemote().sendText(objectMapper.writeValueAsString(message));
            }
        } catch (IOException e) {
            System.err.println("发送消息失败：" + e.getMessage());
            throw e;
        }
    }
    
    public static void broadcastToUser(Long userId, TaskUpdateMessage message) {
        for (TaskWebSocketEndpoint endpoint : webSocketSet) {
            if (endpoint.userId.equals(userId)) {
                try {
                    endpoint.sendMessage(message);
                } catch (IOException e) {
                    System.err.println("向用户 " + userId + " 发送消息失败：" + e.getMessage());
                }
            }
        }
    }
    
    public static void broadcastToAll(TaskUpdateMessage message) {
        for (TaskWebSocketEndpoint endpoint : webSocketSet) {
            try {
                endpoint.sendMessage(message);
            } catch (IOException e) {
                System.err.println("广播消息失败：" + e.getMessage());
            }
        }
    }
    
    public static class TaskUpdateMessage {
        private Long userId;
        private String taskId;
        private Integer status; // 0:待处理, 1:排队中, 2:执行中, 3:成功, 4:失败, 5:已取消
        private String message;
        private String resultUrl;
        
        public TaskUpdateMessage(Long userId, String taskId, Integer status, String message, String resultUrl) {
            this.userId = userId;
            this.taskId = taskId;
            this.status = status;
            this.message = message;
            this.resultUrl = resultUrl;
        }
        
        // Getters and Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getResultUrl() { return resultUrl; }
        public void setResultUrl(String resultUrl) { this.resultUrl = resultUrl; }
    }
}