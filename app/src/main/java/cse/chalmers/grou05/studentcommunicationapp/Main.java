package cse.chalmers.grou05.studentcommunicationapp;

import java.io.IOException;

import cse.chalmers.grou05.studentcommunicationapp.controller.Controller;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import cse.chalmers.grou05.studentcommunicationapp.view.WindowHandler;

public class Main {
  public static void main(String[] args) throws IOException {
    Model model = new Model();
    WindowHandler handler = new WindowHandler();
    Controller controller = new Controller(model, handler);
    
    handler.setView(new ChatWindow(model));
  }
}
