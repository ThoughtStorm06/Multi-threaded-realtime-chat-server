package com.github.thoughtstorm06.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.github.thoughtstorm06.config.DatabasePool;
import com.github.thoughtstorm06.model.Message;

public class messageStoring {

    // messageStoring.java (Update)
public void storeMessage(int userId, Message message) {
    String sql = "INSERT INTO messages (userId, senderName, receiverId, senTime, content) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = DatabasePool.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, userId);
        pstmt.setString(2, message.getSenderName());
        pstmt.setInt(3, message.getReceiverId());
        pstmt.setTimestamp(4, Timestamp.valueOf(message.getSenTime()));
        pstmt.setString(5, message.getMessage(message.getReceiverId())); // Ensure this returns content!
        
        pstmt.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    public List<Message> retrieveMessages(int userId, int receiverId) {
        List<Message> messageList = new ArrayList<>();
        String sql = "SELECT senderName, senTime, content FROM messages WHERE userId = ? AND receiverId = ?";
        
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, receiverId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    String senderName = rs.getString("senderName");
                    Timestamp senTime = rs.getTimestamp("senTime");
                    String content = rs.getString("content");
                    
                    Message message = new Message(senderName, receiverId, content);
                    message.setSenTime(senTime.toLocalDateTime());
                    messageList.add(message);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messageList;
    }
}