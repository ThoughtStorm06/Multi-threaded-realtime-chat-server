CREATE DATABASE message_db;
USE message_db;

CREATE TABLE user (
    user_id INT PRIMARY KEY,
    user_name VARCHAR(255)
);

CREATE TABLE messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    userId INT,
    senderName VARCHAR(255),
    receiverId INT,
    senTime TIMESTAMP,
    content TEXT
);

CREATE TABLE conversation (
    userId INT,
    chatName VARCHAR(255),
    memberId INT,
    FOREIGN KEY (userId) REFERENCES user(user_id)
);