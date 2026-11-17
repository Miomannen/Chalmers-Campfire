package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;

public class ChatLogWindowBuilder {
    public StackPane createChatLogWindow(){
        StackPane textWindow = new StackPane();
        textWindow.setPrefSize(200, 200);
        Label placeHolder = new Label(createPlaceholderMessageLog());
        ScrollPane textBox = new ScrollPane(placeHolder);
        textBox.setFitToHeight(true);
        textBox.setFitToWidth(true);
        textWindow.getChildren().addAll(textBox);

        return textWindow;
    }

    private String createPlaceholderMessageLog(){
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i<20; i++){
            sb.append("Message nr " + i);
            sb.append("\n");
        }
        return sb.toString();
    }
}
