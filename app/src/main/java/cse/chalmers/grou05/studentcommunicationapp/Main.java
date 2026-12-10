package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceOrderController;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class Main extends Application {

  public static void main(String[] args) throws IOException {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {
    // Placeholders until there is a logged-in account
    Account placeHolderAccount = getPlaceHolderAccount();

    Model model = new Model(placeHolderAccount);
    View view = new View(model);
    new MessageInputController(model, view.getMessageInput());
    new ProfileSettingsController(model, view.getProfileSettingsDisplay());
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay()));
    new WorkspaceOrderController(model, view.getWorkspaceListDisplay());

    Scene scene = new Scene(view, 1280, 720); //Set standard size
    stage.setMinWidth(680);
    stage.setMinHeight(405);

    stage.setScene(scene);
    stage.show();
  }


  ///////////////////////////////////////////////////
  /**
   * These are all placeholders
   */
  private static Account getPlaceHolderAccount(){
    Account account = new MainAccount("Account 1");
    generatePlaceholderWorkspaces(5, account);
    return account;
  }

  public static void generatePlaceholderWorkspaces(int amount, Account account){
    for (int i = 0; i < amount; i++) {
      generatePlaceholderWorkspace("workspace " + i, account, 5- i);
    }
  }

  public static void generatePlaceholderWorkspace(String name, Account account,  int channelAmount){
    Workspace workspace = new Workspace(name);
    account.addWorkspace(workspace);
    Profile creator = account.getProfile(workspace);
    for (int i = 0; i < channelAmount; i++) {
      workspace.createChannel(creator, ": Channel " + i, true, List.of());
    }
  }
  /////////////////////////////////////////////////////////

}
