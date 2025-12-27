# Multi-Threaded Real-Time Chat Server

A robust, Java-based chat application utilizing **Socket Programming**, **Multithreading**, and **JDBC Connection Pooling**. This project features a layered architecture (Controller-Repository-Model) to handle real-time messaging, user authentication, and contact management.

## 🚀 Key Features

* **Real-Time Full-Duplex Communication**: Uses independent threads for simultaneous message sending and receiving.
* **Intelligent Message Routing**:
* **Live Relay**: If both users are in a chat session, messages are relayed instantly via sockets.
* **Notification System**: If a user is online but not in the chat session, they receive a notification while the message is saved to the database.
* **Offline Persistence**: Messages for offline users are automatically stored in MySQL for later retrieval.


* **High-Performance Concurrency**: Powered by a `FixedThreadPool` to handle up to 40 parallel client sessions efficiently.
* **Database Connection Pooling**: Optimized MySQL interactions using **HikariCP** to prevent connection leakage and overhead.

## 🏗️ Architecture

The project follows a **Layered Architecture** to ensure separation of concerns:

1. **Controller Layer**: Manages the application flow, menus, and socket I/O.
2. **Model Layer**: Defines core entities like `User`, `Message`, and `Conversation`.
3. **Repository Layer**: Handles all JDBC operations and SQL execution.
4. **Config Layer**: Manages infrastructure like the `DatabasePool` and `iosocket` wrappers.

---

## 🛠️ Tech Stack

* **Language**: Java 8+
* **Concurrency**: `java.util.concurrent` (ExecutorService, ConcurrentHashMap)
* **Networking**: `java.net` (ServerSocket, Socket)
* **Database**: MySQL
* **Connection Pool**: HikariCP

---

## 📋 Database Schema

To set up the database, run the following SQL commands:

```sql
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

```

---

## ⚙️ Setup & Installation

1. **Clone the Repository**:
```bash
git clone https://github.com/yourusername/your-repo-name.git

```


2. **Configure MySQL**:
* Ensure MySQL is running on port `3306`.
* Update `DatabasePool.java` with your MySQL username and password.


3. **Compile the Project**:
```bash
mvn clean compile

```


4. **Run the Server**:
```bash
mvn exec:java "-Dexec.mainClass=com.github.thoughtstorm06.App"

```



---

## 🧵 Threading Model Details

The server utilizes a `FixedThreadPool(40)`. When a client connects:

1. The `Main` thread accepts the connection and submits a task to the pool.
2. A `Worker Thread` picks up the task and manages the entire user lifecycle (Login -> Menu -> Chat).
3. Threads stay occupied in a blocking `while` loop during active sessions and are released back to the pool immediately upon user disconnection or exit.

---
<!-- code_chunk_output -->

- [Multi-Threaded Real-Time Chat Server](#multi-threaded-real-time-chat-server)
  - [🚀 Key Features](#-key-features)
  - [🏗️ Architecture](#️-architecture)
  - [🛠️ Tech Stack](#️-tech-stack)
  - [📋 Database Schema](#-database-schema)
  - [⚙️ Setup & Installation](#️-setup--installation)
  - [🧵 Threading Model Details](#-threading-model-details)

<!-- /code_chunk_output -->

