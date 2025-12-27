package com.github.thoughtstorm06.controller;

import java.net.Socket;
import com.github.thoughtstorm06.config.iosocket;
import com.github.thoughtstorm06.repository.Access;
import com.github.thoughtstorm06.model.User;

public class applicationFlowAuthorize{


    public User authorizeUser(Socket socket,iosocket io) {
        // Authorization logic here
        io.output("Enter:\n1. Login\n2. Register\n3. Exit");
            try {
                while(true) {
                String choice = io.input();
                if (choice.equals("1")) {
                    io.output("Login selected. Please enter your credentials.");
                    io.output("Enter username:");
                    String username = io.input();
                    io.output("Enter user ID (numeric):");
                    String userIdStr = io.input();
                    int userId = Integer.parseInt(userIdStr);
                    User existingUser = new User(username, userId);
                    Access accessRepo = new Access();
                    if (accessRepo.signIn(existingUser)) {
                        io.output("Login successful!");
                        return existingUser;
                    } else {
                        io.output("Login failed. Invalid credentials.");
                }
                }  
            
            //checks for registration, if so, gets user details and stores in database
            else if (choice.equals("2")) {
                io.output("Register selected. Please enter your details.");
                io.output("Enter username:");
                String username = io.input();
                io.output("Enter user ID (numeric):");
                String userIdStr = io.input();
                int userId = Integer.parseInt(userIdStr);
                User newUser = new User(username, userId);
                Access accessRepo = new Access();
                if (accessRepo.signUp(newUser)) {
                    io.output("Registration successful!");
                    return newUser;
                } else {
                    io.output("Registration failed. User may already exist.");
                }
            } 
            else if (choice.equals("3")) {
                io.output("Disconnecting");
                socket.close();
                break;
            }else{
                io.output("Invalid choice. Please try again.");
            }
        }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    } 
    
    

    //menu flow after authorization
    public void mainMenuFlow(Socket socket, iosocket io) {
        io.output("Welcome to the Main Menu!");
        io.output(null);
    }
}
