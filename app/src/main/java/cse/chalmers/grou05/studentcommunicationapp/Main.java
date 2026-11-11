package cse.chalmers.grou05.studentcommunicationapp;

import java.io.IOException;

import cse.chalmers.grou05.studentcommunicationapp.controller.Controller;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.View;

public class Main {
  public static void main(String[] args) throws IOException {
    Model model = new Model();
    View view = new View(model);
    Controller controller = new Controller(model);
    
    System.out.println("Hello World! Press any key to exit.");
    System.in.read(); // Wait for input
  }
}
