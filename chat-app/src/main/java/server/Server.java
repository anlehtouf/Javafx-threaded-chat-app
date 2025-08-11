package server;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

public class Server {
    private final int port;
    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public Server(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        System.out.println("Server starting on port " + port + " ...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New connection from " + socket.getRemoteSocketAddress());
                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                new Thread(handler).start();
            }
        }
    }

    public void broadcast(String message, ClientHandler sender) {
        for (ClientHandler c : clients) {
            c.send(message);
        }
        System.out.println("Broadcast: " + message);
    }

    public void remove(ClientHandler c) {
        clients.remove(c);
        System.out.println("Removed client: " + c.getUserName());
    }

    public static void main(String[] args) throws IOException {
        int port = 5555;
        if (args.length > 0) port = Integer.parseInt(args[0]);
        new Server(port).start();
    }
}
