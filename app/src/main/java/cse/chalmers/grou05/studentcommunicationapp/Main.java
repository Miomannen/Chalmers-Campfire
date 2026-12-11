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
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import javafx.application.Application;
// AI-ÄNDRING (Claude Code) start: needed for the network (Offline/Join/Host dialog at startup)
import cse.chalmers.grou05.studentcommunicationapp.controller.NetworkMessageInputController;
import javafx.application.Platform;
// AI-ÄNDRING (Claude Code) slut
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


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

    Model model = new Model(placeHolderAccount);
    View view = new View(model);
    // AI-ÄNDRING (Claude Code) start
    // Was: new MessageInputController(model, view.getMessageInput());
    // Messages are now sent through a ChatService: offline, join or host is chosen in a dialog at
    // startup (see ChatSetup). NetworkMessageInputController has the same checks as
    // MessageInputController (open channel, canPost), which is left unchanged. The messages come
    // back into the channel's ChatLog, so the chat view shows them exactly as before.
    chatSetup = new ChatSetup(stage, model, view);
    new NetworkMessageInputController(model, view.getMessageInput(), chatSetup.chatService());
    // AI-ÄNDRING (Claude Code) slut
    new ProfileSettingsController(model, view.getProfileSettingsDisplay(), view.getWorkspaceSummaryDisplay());
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay(), view.getWorkspaceSummaryDisplay()));
    new WorkspaceOrderController(model, view.getWorkspaceListDisplay());

    Scene scene = new Scene(view, 1280, 720); //Set standard size
    stage.setMinWidth(680);
    stage.setMinHeight(405);

    stage.setScene(scene);
    // AI-ÄNDRING (Claude Code) start: ask Offline/Join/Host (+ also chat); Cancel quits the app.
    // The scene must be set first, since ChatSetup may swap its root (host-only server view).
    if (!chatSetup.start()) {
      Platform.exit();
      return;
    }
    // AI-ÄNDRING (Claude Code) slut
    stage.show();
  }

  // AI-ÄNDRING (Claude Code) start: leave the chat and stop a hosted server when the window closes,
  // otherwise the server thread would keep the program running.
  @Override
  public void stop() {
    if (chatSetup != null) {
      chatSetup.shutdown();
    }
  }
  // AI-ÄNDRING (Claude Code) slut


  ///////////////////////////////////////////////////
  /**
   * These are STILL all placeholders
   */
  // Workspaces and their channels, in the order they are shown in the workspace rail.
  private static final Map<String, List<String>> PLACEHOLDER_WORKSPACES = placeholderWorkspaces();
  // The channels only invited members can see. All other channels are public.
  // Looked up by name, so these names are only used once in PLACEHOLDER_WORKSPACES.
  private static final Set<String> PRIVATE_CHANNELS =
          Set.of("group-5", "styrelsen", "betalningar", "projektgruppen", "presidiet");

  private static Map<String, List<String>> placeholderWorkspaces() {
    Map<String, List<String>> workspaces = new LinkedHashMap<>();
    workspaces.put("Chalmers", List.of("announcements", "general", "buy-and-sell", "housing"));
    workspaces.put("TDA367 Objectoriented Programming Project 2026", List.of("announcements", "general", "questions", "labs", "group-5"));
    workspaces.put("MVE055 Flervariabelsanalys 2026", List.of("meddelanden", "allmänt", "frågor", "dugga-10-12"));
    workspaces.put("IT-sektionen", List.of("info", "allmänt", "nyheter", "it25", "mottagningen26", "styrelsen"));
    workspaces.put("sexIT", List.of("general", "gasque-6-12", "betalningar"));
    workspaces.put("CFFC", List.of("info", "allmänt", "photo-walks", "darkroom"));
    workspaces.put("Chalmers Cortège Committee", List.of("info", "allmänt", "dagen-c"));
    workspaces.put("Chalmers Ballong Corps", List.of("info", "allmänt", "flygning"));
    workspaces.put("CHARM", List.of("info", "allmänt", "företag", "mässan", "projektgruppen"));
    workspaces.put("GasqueK", List.of("info", "general"));
    workspaces.put("Chalmers Studentkår", List.of("info", "motioner", "presidiet"));
    return workspaces;
  }

  private static Account getPlaceHolderAccount(){
    Account account = new MainAccount("1", "John Doe");
    for(Workspace w : generatePlaceholderWorkspaces()){
      account.addWorkspace(w);
      // Being public doesn't give access, so the placeholder profile has to join the channels.
      // Private channels can't be joined, so access is given directly, like an invite would.
      for(Channel c : w.getAllChannels()){
        if (c.isPublic()) {
          w.joinChannel(account.getProfile(w), c);
        } else {
          w.addProfileAccess(account.getProfile(w), c);
        }
      }
    }
    return account;
  }

  public static List<Workspace> generatePlaceholderWorkspaces(){
    List<Workspace> workspaces = new ArrayList<>();
    int id = 0;
    for (Map.Entry<String, List<String>> entry : PLACEHOLDER_WORKSPACES.entrySet()) {
      workspaces.add(generatePlaceholderWorkspace("" + id, entry.getKey(), entry.getValue()));
      id++;
    }
    return workspaces;
  }

  public static Workspace generatePlaceholderWorkspace(String id, String name, List<String> channelNames){
    Workspace workspace = new Workspace(id, name);
    for (int i = 0; i < channelNames.size(); i++) {
      // The "-" keeps the ids unique, e.g. workspace 1 channel 10 and workspace 11 channel 0.
      String channelName = channelNames.get(i);
      Channel channel = new Channel(id + "-" + i, channelName, !PRIVATE_CHANNELS.contains(channelName));
      workspace.addChannel(channel);
    }
    return workspace;
  }
  /////////////////////////////////////////////////////////

}
