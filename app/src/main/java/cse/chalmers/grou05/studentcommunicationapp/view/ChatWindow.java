package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.List;
import java.util.ArrayList;

public class ChatWindow extends Application{
    List<String> messages = new ArrayList<>(); //should be Conversation in the future


    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {

        Scene scene = new Scene(new ChatLayoutBuilder().createLayout(), 640, 480);

        stage.setScene(scene);
        stage.show();
    }




}