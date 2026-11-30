package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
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
    // Placeholders until there is a logged-in account
    Account account = new MainAccount("placeholder", "Placeholder name");
    Workspace workspace = new Workspace("placeholder", "placeholder workspace");
    account.addWorkspace(workspace);
    Profile profile = account.getProfile(workspace);

    Model model = new Model();
    View view = new View(model);
    MessageInputController controller = new MessageInputController(view.getTextWritingWindow(), profile);
    new ProfileSettingsController(account, profile, view.getProfileSettingsView());
    view.addChannelViewListener(controller);

    stage.setScene(new Scene(view, 640, 480));
    stage.show();
  }
}
