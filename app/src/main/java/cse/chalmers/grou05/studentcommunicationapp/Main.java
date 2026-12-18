package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelMembersController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.DirectMessageController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveWorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileViewController;
import cse.chalmers.grou05.studentcommunicationapp.controller.UserSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceDirectMessageController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceOrderController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceSearchController;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HandlesWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.PlaceholderWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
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
    addPlaceholderDirectMessages(accounts, workspaceList);

    // The direct messages outside the workspaces belong to the app, like the accounts and workspaces.
    Model model = new Model(placeHolderAccount, accounts, workspaces, new DirectMessageRegistry());
    // Your student section's workspace is pinned at the top, under the direct messages.
    workspaceList.stream()
        .filter(workspace -> workspace.getName().equals(PINNED_WORKSPACE))
        .findFirst()
        .ifPresent(model::setPinnedWorkspace);
    // Links in messages open in the computer's web browser.
    View view = new View(model, getHostServices()::showDocument);
    new MessageInputController(model, view.getMessageInput());
    new ProfileSettingsController(model, view.getProfileSettingsDisplay(), view.getWorkspaceSummaryDisplay());
    view.addChannelViewListener(new ChannelController(model, view.getConversationDisplay()));
    view.addWorkspaceViewListener(new WorkspaceController(model, view.getChannelListDisplay(), view.getWorkspaceSummaryDisplay()));
    new WorkspaceOrderController(model, view.getWorkspaceListDisplay());
    new ChannelSearchController(model, view.getChannelSearchDisplay(), view.getChannelListDisplay());
    new LeaveChannelController(model, view.getChannelLeaveDisplay(), view.getChannelListDisplay());
    ProfileViewController profiles = new ProfileViewController(model, view.getProfileOpenDisplay(), view.getProfileDisplay());
    view.addWorkspaceViewListener(profiles);
    DirectMessageController directMessages = new DirectMessageController(model, view.getDirectMessageButtonDisplay(),
        view.getSidebarModeDisplay(), view.getDirectMessageListDisplay(), view.getDirectMessageChatDisplay());
    // In a workspace a found person's profile opens, in the direct messages your direct messages with them.
    new UserSearchController(model, view.getUserSearchDisplay(), profiles::open, directMessages::messagePerson);
    // A click on someone in the member list opens their profile in the same panel as in the chat.
    new ChannelMembersController(model, view.getChannelMembersDisplay(), profiles::open);
    new WorkspaceSearchController(model, view.getWorkspaceSearchDisplay(), view.getWorkspaceSelectDisplay());
    new LeaveWorkspaceController(model, view.getWorkspaceLeaveDisplay(), view.getWorkspaceSelectDisplay());
    view.addWorkspaceViewListener(directMessages);
    view.addWorkspaceViewListener(new WorkspaceDirectMessageController(model, view.getWorkspaceDirectMessageListDisplay(),
        view.getDirectMessageChatDisplay(), view.getProfileMessageDisplay()));
    // The app opens on the direct messages, with nobody's open, so no conversation shows before the user picks one.
    // After the controllers are made, since they show the first workspace and channel when they start.
    directMessages.showDirectMessages();

    Scene scene = new Scene(view, 1280, 720); //Set standard size
    stage.setMinWidth(680);
    stage.setMinHeight(405);

    stage.setTitle("Campfire");
    stage.getIcons().addAll(View.appIcons());
    stage.setScene(scene);
    stage.show();
  }


  ///////////////////////////////////////////////////
  /**
   * These are STILL all placeholders
   */
  // Workspaces and their channels, in the order they are shown in the workspace rail.

  private static final Set<String> PRIVATE_CHANNELS =
          Set.of("group-5", "styrelsen", "betalningar", "projektgruppen", "presidiet");
  // Public channels the placeholder profile hasn't joined, so there is something to find and join in the search.
  private static final Set<String> NOT_JOINED_CHANNELS =
          Set.of("labs", "photo-walks", "darkroom", "flygning");
  // The only private channel the other people are members of too, so that leaving it doesn't delete it.
  private static final String SHARED_PRIVATE_CHANNEL = "group-5";

  private static Map<String, List<String>> placeholderWorkspaces() {
    Map<String, List<String>> workspaces = new LinkedHashMap<>();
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

  // Until there are section workspaces, IT-sektionen is pinned as the logged-in account's section.
  private static final String PINNED_WORKSPACE = "IT-sektionen";

  // The account that is logged in, John Doe. The others are people to find.
  private static final String LOGGED_IN_ACCOUNT_ID = "1";
  private static final Account CHANNEL_CREATOR = PlaceholderWorkspaces.getChannelCreator();

  /** Other people, with the workspaces they are members of (by name, from PLACEHOLDER_WORKSPACES).
   */
  private record PlaceholderPerson(String name, String email, List<String> workspaces) {}

  private static final List<PlaceholderPerson> PLACEHOLDER_PEOPLE = List.of(
          new PlaceholderPerson("Alice Andersson", "alice.andersson@student.chalmers.se",
                  List.of("TDA367 Objectoriented Programming Project 2026", "IT-sektionen")),
          new PlaceholderPerson("Omar Lindqvist", "omar.lindqvist@student.chalmers.se",
                  List.of("TDA367 Objectoriented Programming Project 2026", "sexIT")),
          new PlaceholderPerson("Sara Nilsson", "sara.nilsson@chalmers.se",
                  List.of("TDA367 Objectoriented Programming Project 2026", "MVE055 Flervariabelsanalys 2026")),
          new PlaceholderPerson("Erik Berg", "erik.berg@student.chalmers.se",
                  List.of("CHARM")),
          // In no workspace with you, so a direct message with her is outside the workspaces.
          new PlaceholderPerson("Klara Ek", "klara.ek@student.chalmers.se",
                  List.of()));

  /** A few direct messages, so there is something under "Direct messages". Alice and John have one in
   * two workspaces, so her direct messages have two tabs.
   */
  private static void addPlaceholderDirectMessages(HandlesAccounts accounts, List<Workspace> workspaces) {
    Account john = accounts.getAccount(LOGGED_IN_ACCOUNT_ID);
    Account alice = accounts.getAccount("2");
    Account omar = accounts.getAccount("3");
    for (Workspace w : workspaces) {
      if (w.getName().startsWith("TDA367")) {
        directMessage(w, alice, john, "Hej! Har du hunnit kolla på SDD:n?", "Ja, jag fixar UML-diagrammet ikväll");
      } else if (w.getName().equals("IT-sektionen")) {
        directMessage(w, alice, john, "Kommer du på sektionsmötet på onsdag?");
      } else if (w.getName().equals("sexIT")) {
        directMessage(w, omar, john, "Kan du ta baren 22-00 på gasquen?", "Japp, räkna med mig!");
      }
    }
  }

  // The first one starts it, then they take turns.
  private static void directMessage(Workspace workspace, Account first, Account second, String... texts) {
    Profile firstProfile = first.getProfile(workspace);
    Profile secondProfile = second.getProfile(workspace);
    ObservableConversation chat = workspace.getOrCreateDirectMessage(firstProfile, secondProfile).getChatlog();
    for (int i = 0; i < texts.length; i++) {
      chat.addMessage(new Message(texts[i], i % 2 == 0 ? firstProfile : secondProfile));
    }
  }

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
        workspace.inviteToChannel(CHANNEL_CREATOR.getProfile(workspace),account.getProfile(workspace), c);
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
          w.inviteToChannel(PlaceholderWorkspaces.getChannelCreator().getProfile(w), account.getProfile(w), c);
        }
      }
    }
    return account;
  }




  /////////////////////////////////////////////////////////

}