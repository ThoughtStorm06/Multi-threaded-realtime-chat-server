package com.github.thoughtstorm06.model;

public class User {
    private String user_name;
    private int user_id;     

    public User(String name, int id) {
        this.user_name = name;
        this.user_id = id;    
    }

    public int getId() { return user_id; }
    public void setId(int id) { this.user_id = id; }
    public String getName() { return user_name; }
    public void setName(String name) { this.user_name = name; }
}