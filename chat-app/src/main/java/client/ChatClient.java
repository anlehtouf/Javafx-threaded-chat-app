package client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

public class ChatClient extends Application {
    private TextArea messagesArea;
    private TextField inputField;
    private Button sendBtn;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Thread readerThread;

    // Change host/port if needed
    private final String host = "localhost";
    private final int port = 5555;
    private String userName = "User";

    @Override
    public void start(Stage primaryStage) {
        // ask for username quickly
        TextInputDialog dialog = new TextInputDialog("Guest");
        dialog.setTitle("Enter username");
        dialog.setHeaderText("Choose a username");
        dialog.setContentText("Username:");
        dialog.showAndWait().ifPresent(name -> userName = name.trim().isEmpty() ? "Guest" : name.trim());

        messagesArea = new TextArea();
        messagesArea.setEditable(false);
        messagesArea.setWrapText(true);

        inputField = new TextField();
        inputField.setOnAction(e -> sendMessage());

        sendBtn = new Button("Send");
        sendBtn.setOnAction(e -> sendMessage());

        HBox bottom = new HBox(8, inputField, sendBtn);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        bottom.setPadding(new Insets(8));

        VBox root = new VBox(8, messagesArea, bottom);
        root.setPadding(new Insets(8));
        root.setPrefSize(600, 400);

        primaryStage.setScene(new Scene(root));
        primaryStage.setTitle("Chat Client - " + userName);
        primaryStage.show();

        // connect
        connectToServer();
        

        // close cleanup when window closes
        primaryStage.setOnCloseRequest(e -> {
            shutdown();
        });
    }

    private void connectToServer() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));

            // send username as first line
            out.println(userName);

            // reader thread to receive messages
            readerThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        final String msg = line;
                        Platform.runLater(() -> messagesArea.appendText(msg + "\n"));
                    }
                } catch (IOException e) {
                    Platform.runLater(() -> messagesArea.appendText("Connection closed.\n"));
                } finally {
                    shutdown();
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();
        } catch (IOException e) {
            messagesArea.appendText("Unable to connect to server: " + e.getMessage() + "\n");
        }
    }

    private void sendMessage() {
        String text = inputField.getText();
        if (text == null || text.trim().isEmpty()) return;
        if (out != null) {
            out.println(text);
            inputField.clear();
        } else {
            messagesArea.appendText("Not connected.\n");
        }
    }

    private void shutdown() {
        try {
            if (out != null) {
                out.println("/quit"); // politely notify server
                out.flush();
            }
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
        // don't call Platform.exit() here to allow other windows; close handled by OS
    }

    public static void main(String[] args) {
        launch();
    }
}
