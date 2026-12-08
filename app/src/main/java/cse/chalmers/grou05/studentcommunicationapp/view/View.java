package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsView;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.SidebarView;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class View extends StackPane {
    // All views share one stylesheet. It's added to every scene the app opens.
    public static final String STYLESHEET = View.class.getResource("style.css").toExternalForm();

    // SHORTCUT means Cmd on macOS and Ctrl on Windows/Linux, so this is Cmd+, on a Mac.
    private static final KeyCombination OPEN_SETTINGS_SHORTCUT =
            new KeyCodeCombination(KeyCode.COMMA, KeyCombination.SHORTCUT_DOWN);

    private final Model model;

    private final WorkspaceView workspaceView;
    private final ChannelView channelView;
    private final ChatWindow chatView;
    private final SidebarView sidebarView;
    private final ProfileSettingsView profileSettingsView = new ProfileSettingsView();
    // Created the first time the settings are opened, then reused so the window keeps its position.
    private Stage profileSettingsStage;

    public View(Model model){
        this.model = model;

        workspaceView = new WorkspaceView(model.getWorkspaces());
        channelView = new ChannelView(model.getAccessibleChannels());
        // Empty until ChannelController opens the selected channel.
        chatView = new ChatWindow();
        // Shows the open workspace and your profile in it, when the controllers tell it to.
        sidebarView = new SidebarView(channelView, this::openProfileSettings, OPEN_SETTINGS_SHORTCUT.getDisplayText());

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
        HBox root = new HBox(workspaceView, sidebarView, chatView);
        HBox.setHgrow(chatView, Priority.ALWAYS);
        chatView.setMaxWidth(Double.MAX_VALUE);
        chatView.setMaxHeight(Double.MAX_VALUE);

        getStylesheets().add(STYLESHEET);
        profileSettingsView.getStylesheets().add(STYLESHEET);
        getChildren().add(root);
    }

    // Shows the profile settings in their own window. The window is modal, so the main window
    // can't be used until it's closed, which is how settings dialogs usually behave.
    private void openProfileSettings() {
        if (profileSettingsStage == null) {
            profileSettingsStage = createProfileSettingsStage();
        }
        // Only through the interface, like the controller, so this class doesn't depend on how the view works.
        ProfileSettingsDisplay settings = profileSettingsView;
        settings.clearStatus();
        settings.showProfile(model.getActiveProfile());
        settings.showAccount(model.getActiveAccount());
        profileSettingsStage.show();
        profileSettingsStage.toFront();
    }

    private Stage createProfileSettingsStage() {
        Stage stage = new Stage();
        stage.setTitle("Profile settings");
        stage.initOwner(getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        // The window gets the size the view asks for (its width is set in style.css), and follows it
        // when the view grows or shrinks, e.g. when an error message is shown under the fields.
        stage.setScene(new Scene(profileSettingsView));
        stage.setResizable(false);
        profileSettingsView.needsLayoutProperty().addListener((obs, wasNeeded, isNeeded) -> {
            if (!isNeeded) {
                stage.sizeToScene();
            }
        });
        return stage;
    }

    // Returned as small interfaces, so the controllers don't depend on the whole views.
    public ProfileSettingsDisplay getProfileSettingsDisplay() {return profileSettingsView;}

    public MessageInput getMessageInput(){return chatView.getTextWritingWindow();}

    public ConversationDisplay getConversationDisplay(){return chatView;}

    public WorkspaceListDisplay getWorkspaceListDisplay(){return workspaceView;}

    public ChannelListDisplay getChannelListDisplay(){return channelView;}

    public WorkspaceSummaryDisplay getWorkspaceSummaryDisplay(){return sidebarView;}

    public void addWorkspaceViewListener(WorkspaceViewListener listener){
        workspaceView.addListener(listener);
    }
    public void addChannelViewListener(ChannelViewListener listener){
        channelView.addListener(listener);
    }
}
