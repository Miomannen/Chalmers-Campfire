package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import javafx.application.Application;
// AI-ÄNDRING (Claude Code) start
import javafx.application.Platform;
// AI-ÄNDRING (Claude Code) slut
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class Main extends Application {

  // AI-ÄNDRING (Claude Code) start: kept so stop() can disconnect and stop a hosted server.
  private ChatSetup chatSetup;
  // AI-ÄNDRING (Claude Code) slut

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
    // AI-ÄNDRING (Claude Code) start
    // Was: new MessageInputController(view.getTextWritingWindow(), profile);
    // The controller now sends through a ChatService (offline, join or host is chosen in a
    // dialog at startup, see ChatSetup). Messages come back into the channel's ChatLog as before.
    chatSetup = new ChatSetup(stage, model, view, profile);
    MessageInputController messageInputController = new MessageInputController(view.getTextWritingWindow(), chatSetup.chatService());
    // AI-ÄNDRING (Claude Code) slut
    ProfileSettingsController profileSettingsController = new ProfileSettingsController(placeHolderAccount, profile, view.getProfileSettingsView());
    view.addChannelViewListener(messageInputController);
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay()));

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
