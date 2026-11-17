package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MsgWindowBuilder {
    public StackPane createMsgWindow(){
        StackPane textWindow = new StackPane();
        textWindow.setPrefSize(200, 200);
        Label placeHolder = new Label("would be good to have a box here... good luck! :D");

        textWindow.getChildren().addAll(placeHolder);

        return textWindow;
    }
}
