package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class Main extends Application {

  public static void main(String[] args) throws IOException {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {

    Model model = new Model();
    //Channel channel = new Channel("1", "name1", true);
    View view = new View(model);
    MessageInputController controller = new MessageInputController(view.getTextWritingWindow(), view.getProfile());
    view.addChannelViewListener(controller);

    stage.setScene(new Scene(view, 640, 480));
    stage.show();
  }
}
