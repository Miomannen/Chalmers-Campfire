package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ChannelSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveChannelController;
import cse.chalmers.grou05.studentcommunicationapp.controller.LeaveWorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileSettingsController;
import cse.chalmers.grou05.studentcommunicationapp.controller.ProfileViewController;
import cse.chalmers.grou05.studentcommunicationapp.controller.UserSearchController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceOrderController;
import cse.chalmers.grou05.studentcommunicationapp.controller.WorkspaceSearchController;
import cse.chalmers.grou05.studentcommunicationapp.mockdata.MockDataLoader;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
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
    // The mock database (mockdata/mock-data.json) until there is a real database and a login.
    MockDataLoader.LoadedData data = MockDataLoader.loadDefault();

    Model model = new Model(data.loggedIn(), data.accounts(), data.workspaces());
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
    view.addWorkspaceViewListener(new ProfileViewController(model, view.getProfileOpenDisplay(), view.getProfileDisplay()));

    Scene scene = new Scene(view, 1280, 720); //Set standard size
    stage.setMinWidth(680);
    stage.setMinHeight(405);

    stage.setScene(scene);
    stage.show();
  }
}