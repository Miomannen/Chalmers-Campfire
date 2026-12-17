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
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ProfileOpenDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMembersDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMembersPanel;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfilePanel;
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

/**
 * The application's main JavaFX view.
 * Builds the workspace, channel, chat, and sidebar layout and exposes only the
 * display interfaces and listeners that the controllers need.
 */
public class View extends StackPane {
    private static final String STYLESHEET = View.class.getResource("style.css").toExternalForm();

    private final WorkspaceView workspaceView;
    private final ChannelView channelView;
    private final ChatWindow chatView;
    private final SidebarView sidebarView;
    private final ProfilePanel profilePanel;
    private final ChannelMembersPanel membersPanel = new ChannelMembersPanel();
    private final ProfileSettingsView profileSettingsView = new ProfileSettingsView();
    private final ModalOverlay settingsOverlay;
    private final UserSearchView userSearchView = new UserSearchView(this::closeUserSearch);
    private final ModalOverlay userSearchOverlay;
    private final WorkspaceSearchView workspaceSearchView = new WorkspaceSearchView(this::closeWorkspaceSearch);
    private final ModalOverlay workspaceSearchOverlay;
    private final ConfirmDialog confirmDialog;
    private final ModalOverlay confirmOverlay;

    /**
     * Creates the main view and initializes it with the model's currently available workspaces
     * and channels.
     *
     * @param model the data source used to build the initial workspace and channel lists
     * @param linkOpener opens links from messages, for example in the system web browser
     */
    public View(Model model, LinkOpener linkOpener){
        workspaceView = new WorkspaceView(model.getWorkspaces(), this::confirm);
        channelView = new ChannelView(model.getAccessibleChannels(), this::confirm);
        // Empty until ChannelController opens the selected channel.
        chatView = new ChatWindow(linkOpener, new AttachmentSaveDialog(this));
        sidebarView = new SidebarView(channelView, this::openProfileSettings,
                KeyboardShortcuts.OPEN_SETTINGS.getDisplayText());

        // Hidden until someone's avatar or name is clicked in the chat.
        profilePanel = new ProfilePanel(this::openProfileSettings);

        // Hidden until the members button in the chat header is clicked.
        chatView.setOnToggleMembers(this::toggleMembers);
        // The button in the header shows the same count as the list.
        membersPanel.memberCountProperty().addListener((observable, oldCount, count) -> chatView.setMemberCount(count.intValue()));

        // Workspace rail | sidebar with channels | chat | member list | profile panel.
        HBox appLayout = new HBox(workspaceView, sidebarView, chatView, membersPanel, profilePanel);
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

        closeProfilePanelOnEscape();

        getStylesheets().add(STYLESHEET);
        getChildren().addAll(appLayout, settingsOverlay, userSearchOverlay, workspaceSearchOverlay, confirmOverlay);
    }

    private void toggleMembers() {
        membersPanel.toggle();
        chatView.setMembersShown(membersPanel.isOpen());
    }

    /** A handler and not a filter, so an open dialog gets Esc first and only the dialog closes.*/
    private void closeProfilePanelOnEscape() {
        addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE && profilePanel.isOpen()) {
                profilePanel.closeProfile();
                event.consume();
            }
        });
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

    private void closeUserSearch() {
        userSearchOverlay.close();
    }

    private void openUserSearch() {
        // Refresh the search view from the model before showing it, then place focus in the search field.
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

    /**
     * Returns the display interface used to read and update profile settings.
     *
     * @return the profile settings display
     */
    public ProfileSettingsDisplay getProfileSettingsDisplay() {return profileSettingsView;}

    /**
     * Returns the message input component used by the message input controller.
     *
     * @return the chat message input interface
     */
    public MessageInput getMessageInput(){return chatView.getMessageInput();}

    /**
     * Returns the chat display used to show and select conversations.
     *
     * @return the conversation display
     */
    public ConversationDisplay getConversationDisplay(){return chatView;}

    public ProfileOpenDisplay getProfileOpenDisplay(){return chatView;}

    public ProfileDisplay getProfileDisplay(){return profilePanel;}

    /**
     * Returns the member list of the open channel.
     *
     * @return the channel members display
     */
    public ChannelMembersDisplay getChannelMembersDisplay(){return membersPanel;}

    /**
     * Returns the workspace list display used to order workspaces.
     *
     * @return the workspace list display
     */
    public WorkspaceListDisplay getWorkspaceListDisplay(){return workspaceView;}

    /**
     * Returns the channel list display used to show available channels.
     *
     * @return the channel list display
     */
    public ChannelListDisplay getChannelListDisplay(){return channelView;}

    /**
     * Returns the channel search display used to find channels.
     *
     * @return the channel search display
     */
    public ChannelSearchDisplay getChannelSearchDisplay(){return channelView;}

    /**
     * Returns the window display used to show the leave channel prompt.
     *
     * @return the channel leave display
     */
    public ChannelLeaveDisplay getChannelLeaveDisplay(){return channelView;}

    /**
     * Returns the sidebar display used to show the selected workspace and channel summary.
     *
     * @return the workspace summary display
     */
    public WorkspaceSummaryDisplay getWorkspaceSummaryDisplay(){return sidebarView;}

    /**
     * Returns the display used to search for and add users.
     *
     * @return the user search display
     */
    public UserSearchDisplay getUserSearchDisplay(){return userSearchView;}

    /**
     * Returns the display used to search for and join workspaces.
     *
     * @return the workspace search display
     */
    public WorkspaceSearchDisplay getWorkspaceSearchDisplay(){return workspaceSearchView;}

    /**
     * Returns the workspace rail as only the part that selects a workspace.
     *
     * @return the workspace select display
     */
    public WorkspaceSelectDisplay getWorkspaceSelectDisplay(){return workspaceView;}

    /**
     * Returns the workspace rail as only the part that handles leaving a workspace.
     *
     * @return the workspace leave display
     */
    public WorkspaceLeaveDisplay getWorkspaceLeaveDisplay(){return workspaceView;}

    /**
     * Registers a listener for workspace selection and navigation changes.
     *
     * @param listener the listener to notify when workspace UI state changes
     */
    public void addWorkspaceViewListener(WorkspaceViewListener listener){
        workspaceView.addListener(listener);
    }

    /**
     * Registers a listener for channel selection changes.
     *
     * @param listener the listener to notify when channel UI state changes
     */
    public void addChannelViewListener(ChannelViewListener listener){
        channelView.addListener(listener);
    }
}
