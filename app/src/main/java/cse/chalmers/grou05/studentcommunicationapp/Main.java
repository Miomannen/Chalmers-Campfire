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
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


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
    new ProfileSettingsController(model, view.getProfileSettingsDisplay(), view.getWorkspaceSummaryDisplay());
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay(), view.getWorkspaceSummaryDisplay()));
    new WorkspaceOrderController(model, view.getWorkspaceListDisplay());

    Scene scene = new Scene(view, 1280, 720); //Set standard size
    stage.setMinWidth(680);
    stage.setMinHeight(405);

    stage.setScene(scene);
    stage.show();
  }


  ///////////////////////////////////////////////////
  /**
   * These are STILL all placeholders
   */
  // Workspaces and their channels, in the order they are shown in the workspace rail.
  private static final Map<String, List<String>> PLACEHOLDER_WORKSPACES = placeholderWorkspaces();

  private static Map<String, List<String>> placeholderWorkspaces() {
    Map<String, List<String>> workspaces = new LinkedHashMap<>();
    workspaces.put("Chalmers", List.of("announcements", "general", "buy-and-sell", "housing"));
    // Every course is a workspace of its own.
    workspaces.put("TDA367 Objectoriented Programming Project 2026", List.of("announcements", "general", "questions", "labs"));
    workspaces.put("MVE055 Flervariabelsanalys", List.of("meddelanden", "allmänt", "frågor", "dugga-10-12"));
    workspaces.put("Informationsteknik", List.of("info", "allmänt", "nyheter", "it25", "mottagningen26"));
    workspaces.put("sexIT", List.of("general", "gasque-6-12", "betalningar"));
    workspaces.put("CFFC", List.of("info", "allmänt", "photo-walks", "darkroom"));
    workspaces.put("Chalmers Cortège Committee", List.of("info", "allmänt", "dagen-c"));
    workspaces.put("Chalmers Ballong Corps", List.of("info", "allmänt", "flygning"));
    workspaces.put("CHARM", List.of("info", "allmänt", "företag", "mässan"));
    workspaces.put("GasqueK", List.of("info", "general"));
    workspaces.put("Chalmers Studentkår", List.of("info", "motions"));
    return workspaces;
  }

  private static Account getPlaceHolderAccount(){
    Account account = new MainAccount("1", "John Doe");
    for(Workspace w : generatePlaceholderWorkspaces()){
      account.addWorkspace(w);
      // Being public doesn't give access, so the placeholder profile has to join the channels.
      for(Channel c : w.getAllChannels()){
        w.joinChannel(account.getProfile(w), c);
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
      Channel channel = new Channel(id + "-" + i, channelNames.get(i), true);
      workspace.addChannel(channel);
    }
    return workspace;
  }
  /////////////////////////////////////////////////////////

}
