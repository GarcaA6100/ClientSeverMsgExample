package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class ClientView implements Initializable {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private DataInputStream dis;
    private DataOutputStream dos;
    private Socket socket;
    private boolean connected = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        button_send.setDisable(true);
        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());
        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        try {
            appendMessage("Client", "Connecting to server on localhost:6666...", false);
            socket = new Socket("localhost", 6666);
            connected = true;

            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            Platform.runLater(() -> {
                appendMessage("Client", "Connected to User 1! You can now chat.", false);
                button_send.setDisable(false);
            });

            while (connected) {
                try {
                    String incoming = dis.readUTF();
                    if (incoming.equalsIgnoreCase("exit")) {
                        Platform.runLater(() -> appendMessage("User 1", "[ disconnected ]", true));
                        connected = false;
                        break;
                    }
                    Platform.runLater(() -> appendMessage("User 1", incoming, true));
                } catch (IOException e) {
                    if (connected) Platform.runLater(() -> appendMessage("Client", "Connection lost.", false));
                    connected = false;
                    break;
                }
            }
        } catch (IOException e) {
            Platform.runLater(() -> appendMessage("Client",
                    "Could not connect: " + e.getMessage() + " — Start User 1 first!", false));
        }
    }

    private void sendMessage() {
        if (!connected || dos == null) return;
        String text = tf_message.getText().trim();
        if (text.isEmpty()) return;
        try {
            dos.writeUTF(text);
            appendMessage("User 2 (You)", text, false);
            tf_message.clear();
        } catch (IOException e) {
            appendMessage("Client", "Send failed: " + e.getMessage(), false);
        }
    }

    private void appendMessage(String sender, String message, boolean incoming) {
        Label lbl = new Label(sender + ": " + message);
        lbl.setWrapText(true);
        lbl.setMaxWidth(300);
        lbl.setPadding(new Insets(6, 10, 6, 10));
        lbl.setStyle(incoming
                ? "-fx-background-color: #e0e0e0; -fx-background-radius: 10; -fx-font-size: 13px;"
                : "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 10; -fx-font-size: 13px;");
        HBox hbox = new HBox(lbl);
        hbox.setPadding(new Insets(4, 8, 4, 8));
        hbox.setAlignment(incoming ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        vbox_messages.getChildren().add(hbox);
        sp_main.layout();
        sp_main.setVvalue(1.0);
    }

}
