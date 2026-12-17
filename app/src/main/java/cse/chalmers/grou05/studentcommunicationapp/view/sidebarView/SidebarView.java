package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The column between the workspace rail and the chat: the workspace's name, its channels and your profile.*/
public class SidebarView extends VBox implements WorkspaceSummaryDisplay {
    private final Label workspaceName = new Label();
    private final ProfileCard profileCard = new ProfileCard();
    private final Button findPeopleButton = new Button("Find people");

    public SidebarView(Node channelList, Runnable onEditProfile, String editProfileShortcut) {
        getStyleClass().add("sidebar");
        workspaceName.getStyleClass().add("sidebar-header");
        workspaceName.setMaxWidth(Double.MAX_VALUE);

        profileCard.setOnAction(e -> onEditProfile.run());
        profileCard.setTooltip(new Tooltip("Profile settings (" + editProfileShortcut + ")"));

        findPeopleButton.getStyleClass().add("find-people-button");
        findPeopleButton.setMaxWidth(Double.MAX_VALUE);

        VBox.setVgrow(channelList, Priority.ALWAYS);
        getChildren().addAll(workspaceName, channelList, findPeopleButton, profileCard);
    }

    public void setOnFindPeople(Runnable handler) {
        findPeopleButton.setOnAction(e -> handler.run());
    }

    @Override
    public void showWorkspace(String name, Profile profile) {
        workspaceName.setText(name);
        profileCard.showProfile(profile);
    }
}
