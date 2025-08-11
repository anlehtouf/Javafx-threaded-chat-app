package server;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Server server;
    private PrintWriter out;
    private BufferedReader in;
    private String userName = "Unknown";

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
    }

    public String getUserName() {
        return userName;
    }

    public void send(String message) {
        if (out != null) {
            out.println(message);
            out.flush();
        }
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            // Expect first line to be username
            String name = in.readLine();
            if (name == null) return;
            userName = name.trim();
            server.broadcast(userName + " joined the chat.", this);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().equalsIgnoreCase("/quit")) break;
                String message = userName + ": " + line;
                server.broadcast(message, this);
            }
        } catch (IOException e) {
            System.err.println("Error with client " + userName + ": " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
            server.remove(this);
            server.broadcast(userName + " left the chat.", this);
        }
    }
}
