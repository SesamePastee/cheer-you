package com.cheeryou.config;

import com.cheeryou.common.JwtUtil;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/cheeryou/ws/{token}")
public class ChatWebSocketHandler {

    private static JwtUtil jwtUtil;
    private static final Map<Long, Session> onlineUsers = new ConcurrentHashMap<>();

    public static void setJwtUtil(JwtUtil util) {
        ChatWebSocketHandler.jwtUtil = util;
    }

    public static Map<Long, Session> getOnlineUsers() {
        return onlineUsers;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        try {
            if (!jwtUtil.isTokenValid(token)) {
                session.close();
                return;
            }
            Long userId = jwtUtil.getUserId(token);
            onlineUsers.put(userId, session);
            System.out.println("WebSocket connected: userId=" + userId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("token") String token) {
        if (jwtUtil.isTokenValid(token)) {
            Long userId = jwtUtil.getUserId(token);
            onlineUsers.remove(userId);
            System.out.println("WebSocket disconnected: userId=" + userId);
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        // 客户端发的普通消息暂不处理，消息发送走 REST API
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    public static void sendToUser(Long userId, String message) {
        Session session = onlineUsers.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
