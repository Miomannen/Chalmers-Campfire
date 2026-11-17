package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Window extends Application{


    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        VBox chatLayout = getChatVerticalLayout();
        Scene scene = new Scene(chatLayout, 640, 480);

        stage.setScene(scene);
        stage.show();
    }

    public VBox getChatVerticalLayout(){
        VBox layout = new VBox();
        Insets inset = new Insets(10);
        int spacing = 20;

        layout.setPadding(new Insets(10));
        layout.setSpacing(spacing);

        StackPane chatLogWindow = createChatLogWindow();
        StackPane messageWritingWindow = createMessageWritingWindow();


        layout.getChildren().addAll(chatLogWindow, messageWritingWindow);
        return layout;
    }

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

    public StackPane createMessageWritingWindow(){
        StackPane textWindow = new StackPane();
        textWindow.setPrefSize(200, 200);
        Label placeHolder = new Label("would be good to have a box here... good luck! :D");

        textWindow.getChildren().addAll(placeHolder);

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
