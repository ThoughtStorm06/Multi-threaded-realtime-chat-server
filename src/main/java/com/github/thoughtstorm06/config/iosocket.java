package com.github.thoughtstorm06.config;

import java.net.Socket;
import java.io.*;

public class iosocket implements AutoCloseable {
    private final BufferedReader in;
    private final PrintWriter out;

    public iosocket(Socket socket) throws IOException {
        // Initialize streams ONCE per connection
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void output(String message) {
        out.println(message);
    }

    public String input() throws IOException {
        return in.readLine();
    }

    @Override
    public void close() throws IOException {
        in.close();
        out.close();
    }
}