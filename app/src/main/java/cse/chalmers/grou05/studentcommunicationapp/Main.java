package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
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
    View view = new View(model);

    Scene scene = new Scene(view, 640, 480);
    stage.setScene(scene);
    stage.show();
  }
}
