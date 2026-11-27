package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import javafx.application.Application;
// AI-ÄNDRING (Claude Code) start
import javafx.application.Platform;
// AI-ÄNDRING (Claude Code) slut
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class Main extends Application {

  // AI-ÄNDRING (Claude Code) start: kept so stop() can disconnect and stop a hosted server.
  private ChatSetup chatSetup;
  // AI-ÄNDRING (Claude Code) slut

  public static void main(String[] args) throws IOException {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {
    ChatLog log = new ChatLog();
    View view = new View(log);
    // AI-ÄNDRING (Claude Code) start
    // Was: new MessageInputController(log, view.getTextWritingWindow(), view.getProfile());
    // The controller now sends through a ChatService (offline, join or host is chosen in a
    // dialog at startup, see ChatSetup). Messages come back into the same ChatLog as before.
    chatSetup = new ChatSetup(stage, log, view);
    new MessageInputController(chatSetup.chatService(), view.getTextWritingWindow());
    // AI-ÄNDRING (Claude Code) slut

    stage.setScene(new Scene(view, 640, 480));
    // AI-ÄNDRING (Claude Code) start: ask Offline/Join/Host; Cancel quits the app.
    if (!chatSetup.start()) {
      Platform.exit();
      return;
    }
    // AI-ÄNDRING (Claude Code) slut
    stage.show();
  }

  // AI-ÄNDRING (Claude Code) start: leave the chat and stop a hosted server when the window closes.
  @Override
  public void stop() {
    if (chatSetup != null) {
      chatSetup.shutdown();
    }
  }
  // AI-ÄNDRING (Claude Code) slut
}
