package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The column between the workspace rail and the chat: the workspace's name, its channels and your profile.
 * While the direct messages are chosen in the rail, it shows "Direct messages" and the people instead.*/
public class SidebarView extends VBox implements WorkspaceSummaryDisplay, SidebarModeDisplay {
    private static final String DIRECT_MESSAGES_TITLE = "Direct messages";
    private final Label workspaceName = new Label();
    private final Node channelList;
    private final Node directMessageList;
    /** Kept while the direct messages are shown, so the header and profile card can go back to them.*/
    private String shownWorkspaceName = "";
    private Profile shownProfile;
    private boolean showsDirectMessages = false;
    private final ProfileCard profileCard = new ProfileCard();
    private final Button findPeopleButton = new Button("Find people");

    /**
     * @param channelList the open workspace's channels
     * @param directMessageList the people you have direct messages with, shown instead of the channels
     */
    public SidebarView(Node channelList, Node directMessageList, Runnable onEditProfile, String editProfileShortcut) {
        this.channelList = channelList;
        this.directMessageList = directMessageList;
        getStyleClass().add("sidebar");
        workspaceName.getStyleClass().add("sidebar-header");
        workspaceName.setMaxWidth(Double.MAX_VALUE);

        profileCard.setOnAction(e -> onEditProfile.run());
        profileCard.setTooltip(new Tooltip("Profile settings (" + editProfileShortcut + ")"));

        findPeopleButton.getStyleClass().add("find-people-button");
        findPeopleButton.setMaxWidth(Double.MAX_VALUE);

        VBox.setVgrow(channelList, Priority.ALWAYS);
        VBox.setVgrow(directMessageList, Priority.ALWAYS);
        getChildren().addAll(workspaceName, channelList, directMessageList, findPeopleButton, profileCard);
        showChannelList();
    }

    @Override
    public void showChannelList() {
        showsDirectMessages = false;
        setProfileEditable(true);
        show(true);
        workspaceName.setText(shownWorkspaceName);
        if (shownProfile != null) {
            profileCard.showProfile(shownProfile);
        }
    }

    @Override
    public void showDirectMessageList(String accountName) {
        showsDirectMessages = true;
        show(false);
        workspaceName.setText(DIRECT_MESSAGES_TITLE);
        profileCard.showName(accountName);
        // The account's own name can't be edited, and no workspace's profile is chosen yet.
        setProfileEditable(false);
    }

    @Override
    public void showDirectMessageProfile(Profile profile) {
        profileCard.showProfile(profile);
        setProfileEditable(true);
    }

    /** True while the direct messages are shown instead of the channels. Only mirrors what is on screen:
     * the model decides it, and DirectMessageController shows it here (see SidebarModeDisplay).*/
    public boolean showsDirectMessages() {
        return showsDirectMessages;
    }

    /** False in the direct messages before one is chosen, since there is no profile to edit then.*/
    public boolean canEditProfile() {
        return !profileCard.isDisabled();
    }

    private void setProfileEditable(boolean editable) {
        profileCard.setDisable(!editable);
    }

    /** Only one of the lists is shown. managed=false so the hidden one doesn't take up space.*/
    private void show(boolean channels) {
        channelList.setVisible(channels);
        channelList.setManaged(channels);
        directMessageList.setVisible(!channels);
        directMessageList.setManaged(!channels);
    }

    public void setOnFindPeople(Runnable handler) {
        findPeopleButton.setOnAction(e -> handler.run());
    }

    @Override
    public void showWorkspace(String name, Profile profile) {
        shownWorkspaceName = name;
        shownProfile = profile;
        // Kept for later while the direct messages are shown, which show your account or another profile.
        if (!showsDirectMessages) {
            workspaceName.setText(name);
            profileCard.showProfile(profile);
        }
    }
}
