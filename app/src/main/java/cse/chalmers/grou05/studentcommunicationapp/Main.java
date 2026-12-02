package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceOrderController;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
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
    Workspace workspace = new Workspace("placeholder", "placeholder workspace");
    placeHolderAccount.addWorkspace(workspace);
    Profile profile = placeHolderAccount.getProfile(workspace);

    Model model = new Model(placeHolderAccount);
    View view = new View(model, placeHolderAccount, profile);
    MessageInputController messageInputController = new MessageInputController(view.getTextWritingWindow(), profile);
    ProfileSettingsController profileSettingsController = new ProfileSettingsController(placeHolderAccount, profile, view.getProfileSettingsView());
    view.addChannelViewListener(messageInputController);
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
    Account account = new MainAccount("1", "Account 1");
    for(Workspace w : generatePlaceholderWorkspaces(5)){
      account.addWorkspace(w);
      // Being public doesn't give access, so the placeholder profile has to join the channels.
      for(Channel c : w.getAllChannels()){
        w.joinChannel(account.getProfile(w), c);
      }
    }
    return account;
  }

  public static List<Workspace> generatePlaceholderWorkspaces(int amount){
    List<Workspace> workspaces = new ArrayList<>();
    for (int i = 0; i < amount; i++) {
      workspaces.add(generatePlaceholderWorkspace("" + i, "workspace " + i, 5- i));
    }
    return workspaces;
  }

  public static Workspace generatePlaceholderWorkspace(String id, String name, int channelAmount){
    Workspace workspace = new Workspace(id, name);
    for (int i = 0; i < channelAmount; i++) {
      Channel channel = new Channel(id + i, workspace.getId() + ": Channel " + i, true);
      workspace.addChannel(channel);
    }
    return workspace;
  }
  /////////////////////////////////////////////////////////

}
