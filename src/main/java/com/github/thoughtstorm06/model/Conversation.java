package com.github.thoughtstorm06.model;

public class Conversation {
    private int userId;
    private String chatName;            
    private int memberId;
    

    public Conversation(int userId,String name, int  id) {
        this.userId = userId;
        this.chatName = name;  
        this.memberId = id; 
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getChatName() {
        return chatName;
    }
    public void setChatName(String chatName) {
        this.chatName = chatName;
    }

    public int getUserId() {
        return userId;
    }
    public void setUserId(int userId) {
        this.userId = userId;
    }

}