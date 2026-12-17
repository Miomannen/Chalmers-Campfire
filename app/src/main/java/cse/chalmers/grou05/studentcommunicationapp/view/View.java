package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSearchDisplay;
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
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSelectDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.scene.Node;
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
    private final UserSearchView userSearchView = new UserSearchView();
    private final ModalOverlay userSearchOverlay;
    private final WorkspaceSearchView workspaceSearchView = new WorkspaceSearchView(this::closeWorkspaceSearch);
    private final ModalOverlay workspaceSearchOverlay;
    private final ConfirmDialog confirmDialog;
    private final ModalOverlay confirmOverlay;

    // The model is only read for what to show first. After that the controllers update the views.
    // linkOpener opens the links in messages, e.g. in the web browser.
    public View(Model model, LinkOpener linkOpener){
        workspaceView = new WorkspaceView(model.getWorkspaces(), this::confirm);
        channelView = new ChannelView(model.getAccessibleChannels(), this::confirm);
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
        userSearchOverlay = new ModalOverlay(userSearchView, appLayout);
        workspaceSearchOverlay = new ModalOverlay(workspaceSearchView, appLayout);
        confirmDialog = new ConfirmDialog(this::closeConfirm);
        confirmOverlay = new ModalOverlay(confirmDialog, appLayout);
        sidebarView.setOnFindPeople(this::openUserSearch);
        workspaceView.setOnFindWorkspaces(this::openWorkspaceSearch);

        // No shortcuts while a card is open: the workspace mustn't change under it.
        new KeyboardShortcuts(() -> settingsOverlay.isOpen() || userSearchOverlay.isOpen()
                        || workspaceSearchOverlay.isOpen() || confirmOverlay.isOpen(),
                this::openProfileSettings,
                workspaceView::selectRelative, channelView::selectRelative, chatView::startTyping)
                .installOn(this);

        getStylesheets().add(STYLESHEET);
        getChildren().addAll(appLayout, settingsOverlay, userSearchOverlay, workspaceSearchOverlay, confirmOverlay);
    }

    private void confirm(Node title, String text, String confirmText, Runnable onConfirm) {
        confirmDialog.show(title, text, confirmText, onConfirm);
        confirmOverlay.open();
        confirmDialog.focusCancel();
    }

    private void closeConfirm() {
        confirmOverlay.close();
    }

    private void openProfileSettings() {
        // Lets the controller fill in the saved values before they are shown.
        profileSettingsView.aboutToOpen();
        settingsOverlay.open();
    }

    private void openUserSearch() {
        userSearchView.aboutToOpen();
        userSearchOverlay.open();
        userSearchView.focusSearchField();
    }

    private void openWorkspaceSearch() {
        workspaceSearchView.aboutToOpen();
        workspaceSearchOverlay.open();
        workspaceSearchView.focusSearchField();
    }

    private void closeWorkspaceSearch() {
        workspaceSearchOverlay.close();
    }

    // Returned as small interfaces, so the controllers don't depend on the whole views.
    public ProfileSettingsDisplay getProfileSettingsDisplay() {return profileSettingsView;}

    public MessageInput getMessageInput(){return chatView.getMessageInput();}

    public ConversationDisplay getConversationDisplay(){return chatView;}

    public WorkspaceListDisplay getWorkspaceListDisplay(){return workspaceView;}

    public ChannelListDisplay getChannelListDisplay(){return channelView;}

    public ChannelSearchDisplay getChannelSearchDisplay(){return channelView;}

    public ChannelLeaveDisplay getChannelLeaveDisplay(){return channelView;}

    public WorkspaceSummaryDisplay getWorkspaceSummaryDisplay(){return sidebarView;}

    public UserSearchDisplay getUserSearchDisplay(){return userSearchView;}

    public WorkspaceSearchDisplay getWorkspaceSearchDisplay(){return workspaceSearchView;}

    // Returns the workspace rail as only the part that selects a workspace.
    public WorkspaceSelectDisplay getWorkspaceSelectDisplay(){return workspaceView;}

    // Returns the workspace rail as only the part that handles leaving a workspace.
    public WorkspaceLeaveDisplay getWorkspaceLeaveDisplay(){return workspaceView;}

    public void addWorkspaceViewListener(WorkspaceViewListener listener){
        workspaceView.addListener(listener);
    }
    public void addChannelViewListener(ChannelViewListener listener){
        channelView.addListener(listener);
    }
}
