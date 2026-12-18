package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageLocation;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.DirectMessageChatDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageButtonDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageRow;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageTab;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.SidebarModeDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for the direct messages gathered like in Discord. The button at the top of the rail
 * ({@link DirectMessageButtonDisplay}) shows everyone you have direct messages with, anywhere, in the sidebar
 * ({@link SidebarModeDisplay}, {@link DirectMessageListDisplay}). Choosing someone opens your direct messages with
 * them in the chat ({@link DirectMessageChatDisplay}), with one tab per {@link DirectMessageLocation}: every
 * workspace you share, and "Direct Messages" outside the workspaces.
 * The direct messages under each workspace's channels are {@link WorkspaceDirectMessageController}'s.
 * <p>
 * Whether the direct messages are shown instead of a workspace is only decided by the {@link Model}
 * ({@link Model#isShowingDirectMessages()}); the rail and the sidebar are drawn from it.
 */
public class DirectMessageController implements WorkspaceViewListener {
    /** The id of the tab outside the workspaces, which is no workspace's id. Only used to find the tab again.*/
    static final String OUTSIDE_WORKSPACES_TAB_ID = "direct-messages";
    static final String OUTSIDE_WORKSPACES_TAB_NAME = "Direct Messages";

    private final Model model;
    private final DirectMessageButtonDisplay rail;
    private final SidebarModeDisplay sidebar;
    private final DirectMessageListDisplay list;
    private final DirectMessageChatDisplay chat;
    // The people and tabs last shown, by id, so a click in the view can be found again.
    private final Map<String, Account> shownPeople = new HashMap<>();
    private final Map<String, DirectMessageLocation> shownTabs = new HashMap<>();
    // The person whose direct messages are open, or null.
    private Account openPerson;

    /** @param list everyone you have direct messages with, shown by the button at the top of the rail */
    public DirectMessageController(Model model, DirectMessageButtonDisplay rail, SidebarModeDisplay sidebar,
                                   DirectMessageListDisplay list, DirectMessageChatDisplay chat) {
        this.model = model;
        this.rail = rail;
        this.sidebar = sidebar;
        this.list = list;
        this.chat = chat;
        rail.setOnOpenDirectMessages(this::showDirectMessages);
        list.setOnOpenDirectMessage(id -> openPerson(shownPeople.get(id)));
        chat.setOnSwitchDirectMessageTab(id -> open(openPerson, shownTabs.get(id)));
        showPeople();
    }

    /**
     * A workspace was chosen in the rail, which leaves the direct messages, so its channels are shown.
     * Selects it in the model too, which does nothing if WorkspaceController already did, so the order of the
     * rail's listeners doesn't matter.
     */
    @Override
    public void updateWorkspaceChoice(Workspace workspace) {
        if (workspace == null) {
            return;
        }
        model.selectWorkspace(workspace);
        openPerson = null;
        showMode();
    }

    /**
     * Shows the direct messages with nobody chosen, like clicking the button at the top of the rail.
     * Nothing is open, not even a channel, so no conversation is shown before the user picks one,
     * e.g. when the app starts and someone else might be looking at the screen.
     */
    public void showDirectMessages() {
        openPerson = null;
        model.showDirectMessages();
        showMode();
        chat.showNoConversation();
        showPeople();
    }

    /**
     * Opens your direct messages with the person in the "Direct Messages" tab, outside the workspaces, e.g. someone
     * found in the people search while the direct messages are shown. Also for someone you share a workspace with,
     * whose workspace tabs are still there next to it.
     */
    public void messagePerson(Account person) {
        if (person == null || person.equals(model.getActiveAccount())) {
            return;
        }
        if (!model.isShowingDirectMessages()) {
            showDirectMessages();
        }
        open(person, DirectMessageLocation.outsideWorkspaces());
    }

    // The rail and the sidebar follow the model, the only place that decides if the direct messages are shown.
    // Your account's own name is in the profile card there until someone is chosen, since no workspace is open.
    private void showMode() {
        boolean showsDirectMessages = model.isShowingDirectMessages();
        rail.setDirectMessagesSelected(showsDirectMessages);
        if (showsDirectMessages) {
            sidebar.showDirectMessageList(model.getActiveAccount().getName());
        } else {
            sidebar.showChannelList();
        }
    }

    // Opens the tab with the newest message with them, which the model picks.
    private void openPerson(Account person) {
        if (person != null) {
            open(person, model.getNewestDirectMessageLocation(person));
        }
    }

    // Among the gathered ones, with a tab for every location you can have direct messages with them at.
    private void open(Account person, DirectMessageLocation location) {
        if (person == null || location == null) {
            return;
        }
        DirectMessage directMessage = model.openDirectMessage(person, location);
        openPerson = person;
        // You write as your profile at the location, and see their name there.
        String name = switch (location) {
            case DirectMessageLocation.InWorkspace in -> {
                sidebar.showDirectMessageProfile(model.getActiveAccount().getProfile(in.workspace()));
                yield person.getProfile(in.workspace()).getName();
            }
            case DirectMessageLocation.OutsideWorkspaces outside -> {
                // Your account's own name, which can't be edited, like before anyone is chosen.
                sidebar.showDirectMessageList(model.getActiveAccount().getName());
                yield person.getName();
            }
        };
        chat.showDirectMessage(name, directMessage.getChatlog(), tabs(person), tabId(location));
        showPeople();
    }

    private List<DirectMessageTab> tabs(Account person) {
        shownTabs.clear();
        return model.getDirectMessageLocations(person).stream()
                .map(location -> {
                    shownTabs.put(tabId(location), location);
                    return new DirectMessageTab(tabId(location), tabName(location));
                })
                .toList();
    }

    private static String tabId(DirectMessageLocation location) {
        return switch (location) {
            case DirectMessageLocation.InWorkspace in -> in.workspace().getId();
            case DirectMessageLocation.OutsideWorkspaces outside -> OUTSIDE_WORKSPACES_TAB_ID;
        };
    }

    private static String tabName(DirectMessageLocation location) {
        return switch (location) {
            case DirectMessageLocation.InWorkspace in -> in.workspace().getName();
            case DirectMessageLocation.OutsideWorkspaces outside -> OUTSIDE_WORKSPACES_TAB_NAME;
        };
    }

    // A started direct message shows up in the list, and the open person is selected.
    private void showPeople() {
        List<Account> people = model.getDirectMessageContacts();
        shownPeople.clear();
        people.forEach(person -> shownPeople.put(person.getId(), person));
        list.showDirectMessages(people.stream().map(person -> new DirectMessageRow(person.getId(), person.getName())).toList(),
                openPerson == null ? null : openPerson.getId());
    }
}
