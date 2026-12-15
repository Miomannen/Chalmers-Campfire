package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.AttachmentSaveDialog;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.LinkOpener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsView;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.SidebarView;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

// The app window: puts the parts together and hands them to the controllers as small interfaces.
public class View extends StackPane {
    private static final String STYLESHEET = View.class.getResource("style.css").toExternalForm();

    private final WorkspaceView workspaceView;
    private final ChannelView channelView;
    private final ChatWindow chatView;
    private final SidebarView sidebarView;
    private final ProfileSettingsView profileSettingsView = new ProfileSettingsView();
    private final ModalOverlay settingsOverlay;

    // The model is only read for what to show first. After that the controllers update the views.
    // linkOpener opens the links in messages, e.g. in the web browser.
    public View(Model model, LinkOpener linkOpener){
        workspaceView = new WorkspaceView(model.getWorkspaces());
        channelView = new ChannelView(model.getAccessibleChannels());
        // Empty until ChannelController opens the selected channel.
        chatView = new ChatWindow(linkOpener, new AttachmentSaveDialog(this));
        sidebarView = new SidebarView(channelView, this::openProfileSettings,
                KeyboardShortcuts.OPEN_SETTINGS.getDisplayText());

        // Workspace rail | sidebar with channels | chat.
        HBox appLayout = new HBox(workspaceView, sidebarView, chatView);
        appLayout.getStyleClass().add("app-layout");
        HBox.setHgrow(chatView, Priority.ALWAYS);
        chatView.setMaxWidth(Double.MAX_VALUE);
        chatView.setMaxHeight(Double.MAX_VALUE);

        settingsOverlay = new ModalOverlay(profileSettingsView, appLayout);

        // No shortcuts while the settings are open: the workspace mustn't change under them.
        new KeyboardShortcuts(settingsOverlay::isOpen, this::openProfileSettings,
                workspaceView::selectRelative, channelView::selectRelative, chatView::startTyping)
                .installOn(this);

        getStylesheets().add(STYLESHEET);
        getChildren().addAll(appLayout, settingsOverlay);
    }

    private void openProfileSettings() {
        // Lets the controller fill in the saved values before they are shown.
        profileSettingsView.aboutToOpen();
        settingsOverlay.open();
    }

    // Returned as small interfaces, so the controllers don't depend on the whole views.
    public ProfileSettingsDisplay getProfileSettingsDisplay() {return profileSettingsView;}

    public MessageInput getMessageInput(){return chatView.getMessageInput();}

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
