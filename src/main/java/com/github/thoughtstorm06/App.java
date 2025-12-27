package com.github.thoughtstorm06;

import com.github.thoughtstorm06.model.User;
import com.github.thoughtstorm06.config.*;
import com.github.thoughtstorm06.controller.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

public class App {
    // Standard pool for parallel user handling
    public static final ExecutorService threadPool = Executors.newFixedThreadPool(40);

    // Track online status: Map<UserId, iosocket>
    public static final ConcurrentHashMap<Integer, iosocket> onlineUsers = new ConcurrentHashMap<>();

    // Track current chat partner: Map<UserId, TargetUserId>
    public static final ConcurrentHashMap<Integer, Integer> currentSession = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        DatabasePool.testConnection();
        int port = 8080;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                threadPool.execute(() -> handleUserSession(clientSocket));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleUserSession(Socket socket) {
        try (iosocket io = new iosocket(socket)) {
            applicationFlowAuthorize auth = new applicationFlowAuthorize();
            User user = auth.authorizeUser(socket, io);

            if (user != null) {
                // Register user as online
                onlineUsers.put(user.getId(), io);
                try {
                    applicationFlowMenu menu = new applicationFlowMenu(user, socket, io);
                    menu.menu();
                } finally {
                    // Cleanup session data on exit
                    onlineUsers.remove(user.getId());
                    currentSession.remove(user.getId());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}