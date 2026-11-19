package cse.chalmers.grou05.studentcommunicationapp.view;


import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;

public class TextWritingWindow extends StackPane {
    ChatLog log;
    ChatLogWidow window;

    public TextWritingWindow(ChatLog chatLog, ChatLogWidow w){
        log = chatLog;
        window = w;

        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        TextField textField = new TextField();
        textField.setPrefSize(500, 200);
        textField.setAlignment(Pos.TOP_LEFT);

        Button sendButton = new Button("Send");
        sendButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if(textField.getText() != null && !textField.getText().isEmpty()){
                    Message m = new Message(textField.getText(), "user");
                    log.addMessage(m);
                    window.updateText();
                    textField.clear();
                }
            }
        });

        HBox row = new HBox(textField, sendButton);
        row.setSpacing(10);

        this.getChildren().addAll(row);
    }
}
