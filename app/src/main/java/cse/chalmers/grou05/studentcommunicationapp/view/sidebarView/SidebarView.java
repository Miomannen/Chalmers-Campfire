package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The purple column between the workspace rail and the chat: the open workspace's name on top,
 * its channels in the middle and your profile in it at the bottom.
 * Looks are in style.css (.sidebar).
 */
public class SidebarView extends VBox implements WorkspaceSummaryDisplay {
    private final Label workspaceName = new Label();
    private final ProfileCard profileCard = new ProfileCard();

    // The channel list is passed in, so this class only places it and doesn't depend on how it works.
    public SidebarView(Node channelList, Runnable onEditProfile, String editProfileShortcut) {
        getStyleClass().add("sidebar");
        workspaceName.getStyleClass().add("sidebar-header");
        workspaceName.setMaxWidth(Double.MAX_VALUE);

        profileCard.setOnAction(e -> onEditProfile.run());
        profileCard.setTooltip(new Tooltip("Profile settings (" + editProfileShortcut + ")"));

        VBox.setVgrow(channelList, Priority.ALWAYS);
        getChildren().addAll(workspaceName, channelList, profileCard);
    }

    @Override
    public void showWorkspace(String name, Profile profile) {
        workspaceName.setText(name);
        profileCard.showProfile(profile);
    }
}
