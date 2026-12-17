package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveWorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.UserSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceOrderController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceSearchController;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HandlesWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.PlaceholderWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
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
import java.util.Set;


public class Main extends Application {

  public static void main(String[] args) throws IOException {
    launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception {
    // Placeholders until there is a logged-in account
    List<Workspace> workspaceList = PlaceholderWorkspaces.generatePlaceholderWorkspaces();
    HandlesAccounts accounts = getPlaceholderAccounts(workspaceList);
    Account placeHolderAccount = accounts.getAccount(LOGGED_IN_ACCOUNT_ID);
    HandlesWorkspaces workspaces = new WorkspaceDirectory(workspaceList);

    Model model = new Model(placeHolderAccount, accounts, workspaces);
    // Links in messages open in the computer's web browser.
    View view = new View(model, getHostServices()::showDocument);
    new MessageInputController(model, view.getMessageInput());
    new ProfileSettingsController(model, view.getProfileSettingsDisplay(), view.getWorkspaceSummaryDisplay());
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay(), view.getWorkspaceSummaryDisplay()));
    new WorkspaceOrderController(model, view.getWorkspaceListDisplay());
    new ChannelSearchController(model, view.getChannelSearchDisplay(), view.getChannelListDisplay());
    new LeaveChannelController(model, view.getChannelLeaveDisplay(), view.getChannelListDisplay());
    new UserSearchController(model, view.getUserSearchDisplay());
    new WorkspaceSearchController(model, view.getWorkspaceSearchDisplay(), view.getWorkspaceSelectDisplay());
    new LeaveWorkspaceController(model, view.getWorkspaceLeaveDisplay(), view.getWorkspaceSelectDisplay());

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
  // The channels only invited members can see. All other channels are public.
  // Looked up by name, so these names are only used once in PLACEHOLDER_WORKSPACES.
  private static final Set<String> PRIVATE_CHANNELS =
          Set.of("group-5", "styrelsen", "betalningar", "projektgruppen", "presidiet");
  // Public channels the placeholder profile hasn't joined, so there is something to find and join in the search.
  private static final Set<String> NOT_JOINED_CHANNELS =
          Set.of("buy-and-sell", "housing", "labs", "photo-walks", "darkroom", "flygning");
  // The only private channel the other people are members of too, so that leaving it doesn't delete it.
  private static final String SHARED_PRIVATE_CHANNEL = "group-5";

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

  // The account that is logged in, John Doe. The others are people to find.
  private static final String LOGGED_IN_ACCOUNT_ID = "1";

  // Other people, with the workspaces they are members of (by name, from PLACEHOLDER_WORKSPACES).
  private record PlaceholderPerson(String name, String email, List<String> workspaces) {}

  private static final List<PlaceholderPerson> PLACEHOLDER_PEOPLE = List.of(
          new PlaceholderPerson("Alice Andersson", "alice.andersson@student.chalmers.se",
                  List.of("Chalmers", "TDA367 Objectoriented Programming Project 2026", "IT-sektionen")),
          new PlaceholderPerson("Omar Lindqvist", "omar.lindqvist@student.chalmers.se",
                  List.of("Chalmers", "TDA367 Objectoriented Programming Project 2026", "sexIT")),
          new PlaceholderPerson("Sara Nilsson", "sara.nilsson@chalmers.se",
                  List.of("TDA367 Objectoriented Programming Project 2026", "MVE055 Flervariabelsanalys 2026")),
          new PlaceholderPerson("Erik Berg", "erik.berg@student.chalmers.se",
                  List.of("Chalmers", "CHARM")));

  // All accounts share the same workspaces, so the other people are members of the logged-in account's workspaces.
  private static HandlesAccounts getPlaceholderAccounts(List<Workspace> workspaces){
    HandlesAccounts accounts = new AccountDirectory();
    accounts.addAccount(getPlaceHolderAccount(workspaces));
    int id = 2;
    for (PlaceholderPerson person : PLACEHOLDER_PEOPLE) {
      Account account = new MainAccount("" + id, person.name(), person.email());
      for (Workspace w : workspaces) {
        if (person.workspaces().contains(w.getName())) {
          account.addWorkspace(w);
          giveAccessToSharedPrivateChannel(account, w);
        }
      }
      accounts.addAccount(account);
      id++;
    }
    return accounts;
  }

  private static void giveAccessToSharedPrivateChannel(Account account, Workspace workspace) {
    for (Channel c : workspace.getAllChannels()) {
      if (c.getName().equals(SHARED_PRIVATE_CHANNEL)) {
        workspace.addProfileAccess(account.getProfile(workspace), c);
      }
    }
  }

  private static Account getPlaceHolderAccount(List<Workspace> workspaces){
    Account account = new MainAccount(LOGGED_IN_ACCOUNT_ID, "John Doe");
    for(Workspace w : workspaces){
      account.addWorkspace(w);
      // Being public doesn't give access, so the placeholder profile has to join the channels.
      // Private channels can't be joined, so access is given directly, like an invite would.
      for(Channel c : w.getAllChannels()){
        if (NOT_JOINED_CHANNELS.contains(c.getName())) {
          continue;
        } else if (c.isPublic()) {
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

  public static Workspace generatePlaceholderWorkspace(String id, String name, List<String> channelNames) {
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