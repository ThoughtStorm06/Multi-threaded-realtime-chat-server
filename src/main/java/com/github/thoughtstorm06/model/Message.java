package com.github.thoughtstorm06.model;

import java.time.LocalDateTime;

public class Message {
    private String senderName;
    private int userId; 
    private int receiverId;
    private LocalDateTime senTime;
    private String content;

    public Message(String senderName, int receiverId, String content) {
        this.senderName = senderName;
        this.receiverId = receiverId; 
        this.content = content;
        this.senTime = LocalDateTime.now();     
    }

    // Standard getter for database storage
    public String getContent() {
        return content;
    }

    // Existing privacy check logic for display
    public String getMessage(int viewerId) {
        if (this.receiverId == viewerId || this.userId == viewerId) {
            return content;               
        }
        return null;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public LocalDateTime getSenTime() { return senTime; }
    public void setSenTime(LocalDateTime senTime) { this.senTime = senTime; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}