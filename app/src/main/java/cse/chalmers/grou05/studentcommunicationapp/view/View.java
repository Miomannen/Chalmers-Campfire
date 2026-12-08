package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsView;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class View extends StackPane {
    // All views share one stylesheet. It's added to every scene the app opens.
    public static final String STYLESHEET = View.class.getResource("style.css").toExternalForm();

    // SHORTCUT means Cmd on macOS and Ctrl on Windows/Linux, so this is Cmd+, on a Mac.
    private static final KeyCombination OPEN_SETTINGS_SHORTCUT =
            new KeyCodeCombination(KeyCode.COMMA, KeyCombination.SHORTCUT_DOWN);

    Model model;

    WorkspaceView workspaceView;
    ChannelView channelView;
    ChatWindow chatView;
    ProfileSettingsView profileSettingsView = new ProfileSettingsView();
    Button profileSettingsButton = new Button("Profile settings");
    // Created the first time the button is pressed, then reused so the window keeps its position.
    private Stage profileSettingsStage;

    public View(Model model){
        this.model = model;

        workspaceView = new WorkspaceView(model.getWorkspaces());
        channelView = new ChannelView(model.getAccessibleChannels());
        // Empty until ChannelController opens the selected channel.
        chatView = new ChatWindow();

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

        // The design's three columns: workspace rail | sidebar with channels | chat.
        // The profile button sits at the bottom of the sidebar, like in the design.
        VBox sidebar = new VBox(channelView, profileSettingsButton);
        sidebar.getStyleClass().add("sidebar");
        VBox.setVgrow(channelView, Priority.ALWAYS);
        profileSettingsButton.setMaxWidth(Double.MAX_VALUE);

        HBox root = new HBox(workspaceView, sidebar, chatView);
        HBox.setHgrow(chatView, Priority.ALWAYS);
        chatView.setMaxWidth(Double.MAX_VALUE);
        chatView.setMaxHeight(Double.MAX_VALUE);

        getStylesheets().add(STYLESHEET);
        profileSettingsView.getStylesheets().add(STYLESHEET);
        getChildren().add(root);
    }

    public ProfileSettingsDisplay getProfileSettingsDisplay() {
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
        profileSettingsView.clearStatus();
        profileSettingsView.showProfile(model.getActiveProfile());
        profileSettingsView.showAccount(model.getActiveAccount());
        profileSettingsStage.show();
        profileSettingsStage.toFront();
    }

    // Returned as small interfaces, so the controllers don't depend on the whole views.
    public MessageInput getMessageInput(){return chatView.getTextWritingWindow();}

    public ConversationDisplay getConversationDisplay(){return chatView;}

    public WorkspaceListDisplay getWorkspaceListDisplay(){return workspaceView;}

    public ChannelListDisplay getChannelListDisplay(){return channelView;}

    public void addWorkspaceViewListener(WorkspaceViewListener listener){
        workspaceView.addListener(listener);
    }
    public void addChannelViewListener(ChannelViewListener listener){
        channelView.addListener(listener);
    }
}
