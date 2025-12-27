package com.github.thoughtstorm06.model;

import java.time.LocalDateTime;

public class Message {
    private String senderName;
    private int userId;  //sender's userId
    private int receiverId;
    private LocalDateTime senTime;    // The specific person this 'copy' is for
    private String content;

    public Message(String senderName, int receiverId, String content) {
        this.senderName = senderName;
        this.receiverId = receiverId; // Set during the 'division' loop
        this.content = content;
        this.senTime = LocalDateTime.now();     
    }

    // Your privacy check logic
    public String getMessage(int viewerId) {
        if (this.receiverId == viewerId) {
            return content;               
        }
        return null;

    }
    public String setMessage(String content) {
        this.content = content;
        return content;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public LocalDateTime getSenTime() {
        return senTime;
    }

    public void setSenTime(LocalDateTime senTime) {
        this.senTime = senTime;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
}