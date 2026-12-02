package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsView;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class View extends StackPane {
    // SHORTCUT means Cmd on macOS and Ctrl on Windows/Linux, so this is Cmd+, on a Mac.
    private static final KeyCombination OPEN_SETTINGS_SHORTCUT =
            new KeyCodeCombination(KeyCode.COMMA, KeyCombination.SHORTCUT_DOWN);

    Model model;

    WorkspaceView workspaceView;
    ChannelView channelView;
    // Placeholders until there is a logged-in account (issue #23). The profile is the account's profile
    // in the placeholder workspace, and it's shared by the chat and the profile settings.
    //Account account = new MainAccount("placeholder", "Placeholder name");
    //Workspace workspace = new Workspace("placeholder", "Placeholder workspace");
    //Profile profile = joinPlaceholderWorkspace();
    Account account;
    Profile profile;
    ChatWindow chatView;
    ProfileSettingsView profileSettingsView = new ProfileSettingsView();
    Button profileSettingsButton = new Button("Profile settings");
    // Created the first time the button is pressed, then reused so the window keeps its position.
    private Stage profileSettingsStage;

    public View(Model model, Account account, Profile profile){
        this.model = model;

        this.account = account;
        this.profile = profile;


        workspaceView = new WorkspaceView(model.getWorkspaces());
        channelView = new ChannelView(model.getAccessibleChannels());
        // Empty until ChannelController opens the selected channel.
        chatView = new ChatWindow();

        //setUpPlaceholderProfile();
        profileSettingsButton.setOnAction(e -> openProfileSettings());
        profileSettingsButton.setTooltip(new Tooltip("Profile settings (" + OPEN_SETTINGS_SHORTCUT.getDisplayText() + ")"));

        // The scene doesn't exist yet in the constructor, so the shortcut is added once the view is placed in one.
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.getAccelerators().remove(OPEN_SETTINGS_SHORTCUT);
            }
            if (newScene != null) {
                newScene.getAccelerators().put(OPEN_SETTINGS_SHORTCUT, this::openProfileSettings);
            }
        });

        // Top bar with the settings button pushed to the right.
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(spacer, profileSettingsButton);

        HBox mainLayout = new HBox();
        mainLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setSpacing(10);
        chatView.setMaxWidth(Double.MAX_VALUE);
        chatView.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(chatView, Priority.ALWAYS);

        mainLayout.getChildren().addAll(workspaceView, channelView, chatView);

        VBox root = new VBox(10, topBar, mainLayout);
        VBox.setVgrow(mainLayout, Priority.ALWAYS);

        root.setPadding(new Insets(10));
        this.getChildren().addAll(root);
    }

    public ProfileSettingsView getProfileSettingsView() {
        return profileSettingsView;
    }

    // Shows the profile settings in their own window. The window is modal, so the main window
    // can't be used until it's closed, which is how settings dialogs usually behave.
    private void openProfileSettings() {
        if (profileSettingsStage == null) {
            profileSettingsStage = new Stage();
            profileSettingsStage.setTitle("Profile settings");
            profileSettingsStage.initOwner(getScene().getWindow());
            profileSettingsStage.initModality(Modality.WINDOW_MODAL);
            profileSettingsStage.setScene(new Scene(profileSettingsView, 340, 520));
        }
        profileSettingsView.clearError();
        profileSettingsView.showProfile(profile);
        profileSettingsView.showAccount(account);
        profileSettingsStage.show();
        profileSettingsStage.toFront();
    }

    /*private Profile joinPlaceholderWorkspace() {
        account.addWorkspace(workspace);
        return account.getProfile(workspace);
    }*/

    // This is a placeholder until there is a controller and a logged-in account (issue #23).
    // The wiring below should then move to the controller.
    private void setUpPlaceholderProfile() {
        profileSettingsView.showProfile(profile);
        profileSettingsView.showAccount(account);

        // The profile's name is the display name in this workspace. The account's real name can't be changed.
        profileSettingsView.setOnSaveDisplayName(displayName -> {
            profile.setName(displayName);
            profileSettingsView.showProfile(profile);
        });
        // The model rejects invalid emails, so show the reason instead of crashing.
        profileSettingsView.setOnSaveEmail(email -> {
            try {
                account.setEmail(email);
            } catch (IllegalArgumentException ex) {
                profileSettingsView.showError(ex.getMessage());
            }
            profileSettingsView.showAccount(account);
        });
        profileSettingsView.setOnAddTitle(newTitle -> {
            if (!profile.getTitles().contains(newTitle)) {
                profile.addTitle(newTitle);
            }
            profileSettingsView.showProfile(profile);
        });
        profileSettingsView.setOnRemoveTitle(removedTitle -> {
            profile.removeTitle(removedTitle);
            profileSettingsView.showProfile(profile);
        });
    }

    public TextWritingWindow getTextWritingWindow() {
        return chatView.getTextWritingWindow();
    }

    // Returned as small interfaces, so the controllers don't depend on the whole views.
    public ConversationDisplay getConversationDisplay(){return chatView;}

    public ChannelListDisplay getChannelListDisplay(){return channelView;}

    // The profile that sends messages in the chat. Read on each send, so a name change applies to new messages.
    public Profile getProfile() {
        return profile;
    }

    public void addWorkspaceViewListener(WorkspaceViewListener listener){
        workspaceView.addListener(listener);
    }
    public void addChannelViewListener(ChannelViewListener listener){
        channelView.addListener(listener);
    }
}
