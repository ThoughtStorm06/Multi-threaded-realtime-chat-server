package com.github.thoughtstorm06.controller;

import com.github.thoughtstorm06.App;
import com.github.thoughtstorm06.model.*;
import com.github.thoughtstorm06.config.*;
import com.github.thoughtstorm06.repository.*;
import java.net.Socket;
import java.io.IOException;
import java.util.Map;
import java.util.List;

public class applicationFlowMenu {
    private final User currentUser;
    private final Socket currentSocket;
    private final iosocket io;
    
    private final Access accessRepo = new Access();
    private final contactLog contactRepo = new contactLog();
    private final messageStoring messageRepo = new messageStoring();

    public applicationFlowMenu(User currentUser, Socket currentSocket, iosocket io) {
        this.currentUser = currentUser;
        this.currentSocket = currentSocket;
        this.io = io;
    }

    public void menu() {
        try {
            while (true) {
                if (currentSocket.isClosed()) break;

                io.output("\n--- Welcome " + currentUser.getName() + " ---");
                io.output("1. Update Name\n2. Delete Account\n3. Check Contacts\n4. Add Contact\n7. Start Chatting\n8. Exit");

                String choice = io.input();
                if (choice == null || choice.equals("8")) break;

                handleChoice(choice);
            }
        } catch (IOException e) {
            System.err.println("Menu Error: " + e.getMessage());
        }
    }

    private void handleChoice(String choice) throws IOException {
        switch (choice) {
            case "1":
                io.output("Enter new username:");
                String newName = io.input();
                if (accessRepo.updateName(currentUser, newName)) {
                    currentUser.setName(newName);
                    io.output("Name updated!");
                }
                break;
            case "2":
                io.output("Confirm delete? (yes/no)");
                if ("yes".equalsIgnoreCase(io.input())) {
                    accessRepo.deleteUser(currentUser);
                    currentSocket.close();
                }
                break;
            case "3":
                Map<String, Integer> contacts = contactRepo.readContactLog(currentUser.getId());
                io.output("Contacts: " + contacts.toString());
                break;
            case "4": // Add Contact
    io.output("Enter Member ID to add:");
    try{
    int memberId = Integer.parseInt(io.input());
    
    // Use the new existence-only check
    if (accessRepo.checkUserExists(memberId)) { 
        io.output("Enter Chat Name for this contact:");
        String chatName = io.input();
        contactRepo.addContactLog(currentUser.getId(), new Conversation(currentUser.getId(), chatName, memberId));
        io.output("Contact added successfully!");
    } else {
        io.output("User ID not found in system.");
        
    }
    }catch (NumberFormatException e) {
                io.output("Invalid ID. Please enter numbers only.");
            }
    break;
            case "5": // Remove a Contact
                io.output("Enter the Member ID of the contact you wish to remove:");
                try {
                    String inputId = io.input();
                    if (inputId != null) {
                       int removeId = Integer.parseInt(inputId);
                        // Calls the DELETE query in contactLog repository
                        if (contactRepo.deleteContactLog(currentUser.getId(), removeId)) {
                            io.output("Contact removed successfully.");
                        } else {
                            io.output("Failed to remove contact. Verify the ID is correct.");
                        }
                    }
                } catch (NumberFormatException e) {
                    io.output("Invalid ID format. Please enter a numeric ID.");
                }
                break;

            case "6": // Update Chat Name (Nickname for a contact)
                io.output("Enter the Member ID of the contact to update:");
                try {
                    String targetMemberStr = io.input();
                    if (targetMemberStr != null) {
                        int targetMemberId = Integer.parseInt(targetMemberStr);
            
                        io.output("Enter the new Chat Name/Nickname:");
                        String newChatName = io.input();
            
                        // Calls the UPDATE query in contactLog repository
                        if (contactRepo.updateChatName(currentUser.getId(), targetMemberId, newChatName)) {
                            io.output("Chat name updated to: " + newChatName);
                        } else {
                            io.output("Update failed. Check if the contact exists.");
                        }
                    }
                } catch (NumberFormatException e) {
                    io.output("Invalid ID format.");
                }
                break;
            case "7":
                startChatSession();
                break;
        }   
    }

    private void startChatSession() throws IOException {
    io.output("Enter User ID to message:");
    String targetInput = io.input();
    
    // EDGE CASE: Handle null or empty input to prevent crashes
    if (targetInput == null || targetInput.trim().isEmpty()) {
        return;
    }

    try {
        // DATA TYPE FIX: Safely parse the ID
        int targetId = Integer.parseInt(targetInput.trim());

        // EDGE CASE: Prevent users from chatting with themselves
        if (targetId == currentUser.getId()) {
            io.output("Error: You cannot start a chat with yourself.");
            return;
        }

        // VALIDATION: Ensure the target is actually in the user's contact list
        Map<String, Integer> contacts = contactRepo.readContactLog(currentUser.getId());
        if (!contacts.containsValue(targetId)) {
            io.output("User ID " + targetId + " is not in your contact list. Please add them first.");
            return;
        }

        // 1. FETCH PAST MESSAGES
        io.output("--- Loading Chat History ---");
        List<Message> history = messageRepo.retrieveMessages(currentUser.getId(), targetId);
        if (history.isEmpty()) {
            io.output("No past messages found.");
        } else {
            for (Message m : history) {
                io.output("[" + m.getSenTime() + "] " + m.getSenderName() + ": " + m.getMessage(targetId));
            }
        }
        io.output("--- End of History ---");

        // 2. ENTER LIVE SESSION
        App.currentSession.put(currentUser.getId(), targetId);
        io.output("Chatting with ID: " + targetId + " (Type 'exit' to return to menu)");

        while (true) {
            String content = io.input();
            // EDGE CASE: Handle client disconnection (null) or manual exit
            if (content == null || content.equalsIgnoreCase("exit")) {
                break;
            }

            // Create message object and sync sender ID type
            Message msg = new Message(currentUser.getName(), targetId, content);
            msg.setUserId(currentUser.getId()); 

            // FIX: Always store in DB. Original code lost live messages
            messageRepo.storeMessage(currentUser.getId(), msg);

            // 3. LIVE DELIVERY LOGIC
            iosocket targetIo = App.onlineUsers.get(targetId);
            if (targetIo != null) {
                Integer targetsCurrentPartner = App.currentSession.get(targetId);
                
                // Only send live text if they are looking at our chat
                if (targetsCurrentPartner != null && targetsCurrentPartner == currentUser.getId()) {
                    targetIo.output("\n[LIVE] " + currentUser.getName() + ": " + content);
                } else {
                    // Send notification if they are online but busy elsewhere
                    targetIo.output("\n[NOTIFICATION] New message from " + currentUser.getName());
                }
            }
        }
    } catch (NumberFormatException e) {
        // EDGE CASE: Handle non-numeric IDs
        io.output("Error: Please enter a valid numeric User ID.");
    } finally {
        // CLEANUP: Ensure the user is removed from current sessions on exit
        App.currentSession.remove(currentUser.getId());
        io.output("Exited chat session.");
    }
}
}