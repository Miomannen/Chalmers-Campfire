package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageLocation;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.DirectMessageChatDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageButtonDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageRow;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageTab;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileMessageDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.SidebarModeDisplay;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class DirectMessageControllerTest {
    private final Workspace tda367 = new Workspace("w1", "TDA367");
    private final Workspace itSektionen = new Workspace("w2", "IT-sektionen");
    private final Workspace charm = new Workspace("w3", "CHARM");
    private final Account me = new MainAccount("1", "Mio");
    private final Account alice = new MainAccount("2", "Alice");
    private final Account bob = new MainAccount("3", "Bob");
    private final Account carl = new MainAccount("4", "Carl");
    private final FakeRail rail = new FakeRail();
    private final FakeSidebar sidebar = new FakeSidebar();
    private final FakeList list = new FakeList();
    private final FakeList workspaceList = new FakeList();
    private final FakeChat chat = new FakeChat();
    private final FakeProfile profile = new FakeProfile();
    private final Model model;
    private final DirectMessageController controller;
    private final WorkspaceDirectMessageController workspaceController;

    // TDA367 is active. Alice is in TDA367 and IT-sektionen with you, Bob only in CHARM, Carl in none of yours.
    public DirectMessageControllerTest() {
        for (Workspace workspace : List.of(tda367, itSektionen, charm)) {
            me.addWorkspace(workspace);
        }
        alice.addWorkspace(tda367);
        alice.addWorkspace(itSektionen);
        bob.addWorkspace(charm);
        AccountDirectory accounts = new AccountDirectory();
        for (Account account : List.of(me, alice, bob, carl)) {
            accounts.addAccount(account);
        }
        model = new Model(me, accounts);
        // Both, as in Main: the gathered direct messages, and those under the workspace's channels.
        controller = new DirectMessageController(model, rail, sidebar, list, chat);
        workspaceController = new WorkspaceDirectMessageController(model, workspaceList, chat, profile);
    }

    private List<DirectMessageTab> aliceTabs() {
        return List.of(new DirectMessageTab("w1", "TDA367"), new DirectMessageTab("w2", "IT-sektionen"));
    }

    @Test
    public void nobodyIsListedAtFirst() {
        assertEquals(List.of(), list.people);
    }

    // As when the app starts: a channel is open, and is closed so nothing shows.
    @Test
    public void showingTheDirectMessagesOpensNobodyAndClosesTheChannel() {
        model.selectChannel(tda367.createChannel(me.getProfile(tda367), "general", true));

        controller.showDirectMessages();

        assertTrue(rail.selected);
        assertTrue(sidebar.showsDirectMessages);
        assertTrue(chat.showsNothing);
        assertFalse(model.hasOpenConversation());
        assertNull(list.selectedId);
    }

    @Test
    public void theButtonShowsTheDirectMessagesWithNothingOpen() {
        model.openDirectMessage(alice, tda367);

        rail.onOpen.run();

        assertTrue(rail.selected);
        assertTrue(sidebar.showsDirectMessages);
        // Your account's own name, since no workspace is open.
        assertEquals("Mio", sidebar.accountName);
        assertNull(sidebar.profile);
        assertTrue(chat.showsNothing);
        assertFalse(model.hasOpenConversation());
        assertEquals(List.of(new DirectMessageRow("2", "Alice")), list.people);
        assertNull(list.selectedId);
    }

    // --- under the workspace's channels ---

    @Test
    public void messagingSomeoneOpensTheDirectMessageUnderTheWorkspacesChannelsWithoutTabs() {
        profile.onMessage.accept(alice.getProfile(tda367));

        assertFalse(rail.selected);
        assertFalse(sidebar.showsDirectMessages);
        assertEquals(Optional.of(DirectMessageLocation.in(tda367)), model.getOpenDirectMessageLocation());
        assertEquals("Alice", chat.otherName);
        assertSame(model.getActiveDirectMessage().orElseThrow().getChatlog(), chat.conversation);
        assertEquals(List.of(), chat.tabs);
        assertEquals(List.of(new DirectMessageRow("2", "Alice")), workspaceList.people);
        assertEquals("2", workspaceList.selectedId);
        // Also among the gathered ones, but not open there.
        rail.onOpen.run();
        assertEquals(List.of(new DirectMessageRow("2", "Alice")), list.people);
        assertNull(list.selectedId);
    }

    @Test
    public void choosingSomeoneUnderTheChannelsOpensTheirDirectMessageInThatWorkspace() {
        model.openDirectMessage(alice, tda367);
        workspaceController.updateWorkspaceChoice(tda367);

        workspaceList.onOpen.accept("2");

        assertEquals(Optional.of(DirectMessageLocation.in(tda367)), model.getOpenDirectMessageLocation());
        assertEquals("Alice", chat.otherName);
        assertEquals("2", workspaceList.selectedId);
    }

    @Test
    public void onlyTheActiveWorkspacesDirectMessagesAreUnderItsChannels() {
        model.openDirectMessage(alice, itSektionen);

        workspaceController.updateWorkspaceChoice(tda367);

        assertEquals(List.of(), workspaceList.people);
    }

    // --- gathered at the top of the rail ---

    @Test
    public void choosingSomeoneGatheredOpensTheirDirectMessagesWithATabPerWorkspace() {
        model.openDirectMessage(alice, tda367);
        rail.onOpen.run();

        list.onOpen.accept("2");

        assertTrue(rail.selected);
        assertEquals(aliceTabs(), chat.tabs);
        assertEquals("w1", chat.selectedTabId);
        assertEquals("2", list.selectedId);
        // You write as your profile in the tab's workspace.
        assertSame(me.getProfile(tda367), sidebar.profile);
    }

    @Test
    public void anotherTabOpensTheDirectMessageInThatWorkspace() {
        model.openDirectMessage(alice, tda367);
        rail.onOpen.run();
        list.onOpen.accept("2");
        DirectMessage inTda367 = model.getActiveDirectMessage().orElseThrow();

        chat.onSwitch.accept("w2");

        assertEquals(Optional.of(DirectMessageLocation.in(itSektionen)), model.getOpenDirectMessageLocation());
        assertNotSame(inTda367, model.getActiveDirectMessage().orElseThrow());
        assertEquals("w2", chat.selectedTabId);
    }

    @Test
    public void choosingSomeoneInTheListOpensTheWorkspaceWithTheNewestMessage() {
        model.openDirectMessage(alice, itSektionen);
        model.sendMessage("hej", List.of());
        rail.onOpen.run();

        list.onOpen.accept("2");

        assertEquals(Optional.of(DirectMessageLocation.in(itSektionen)), model.getOpenDirectMessageLocation());
        assertEquals("w2", chat.selectedTabId);
        assertEquals("2", list.selectedId);
    }

    // As in the app, WorkspaceController selects the workspace in the model first, which leaves the direct messages.
    @Test
    public void choosingAWorkspaceGoesBackToItsChannels() {
        rail.onOpen.run();

        model.selectWorkspace(tda367);
        controller.updateWorkspaceChoice(tda367);

        assertFalse(rail.selected);
        assertFalse(sidebar.showsDirectMessages);
    }

    // Selects the workspace in the model itself, so it works whatever order the rail's listeners are told in.
    @Test
    public void choosingAWorkspaceLeavesTheDirectMessagesEvenBeforeWorkspaceControllerRuns() {
        rail.onOpen.run();

        controller.updateWorkspaceChoice(tda367);

        assertFalse(model.isShowingDirectMessages());
        assertFalse(rail.selected);
        assertFalse(sidebar.showsDirectMessages);
    }

    // --- outside the workspaces ---

    @Test
    public void messagingSomeoneYouShareNoWorkspaceWithOpensTheDirectMessagesTab() {
        controller.messagePerson(carl);

        assertTrue(rail.selected);
        assertTrue(model.isAppDirectMessageOpen());
        assertEquals("Carl", chat.otherName);
        assertEquals(List.of(new DirectMessageTab(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, "Direct Messages")), chat.tabs);
        assertEquals(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, chat.selectedTabId);
        assertEquals("4", list.selectedId);
        // You write as your account there, so the card shows its name, like before anyone is chosen.
        assertEquals("Mio", sidebar.accountName);
        assertNull(sidebar.profile);
    }

    // From the people search: the "Direct Messages" tab first, with their workspace tabs next to it.
    @Test
    public void messagingSomeoneYouShareAWorkspaceWithAlsoOpensTheDirectMessagesTab() {
        controller.messagePerson(alice);

        assertTrue(model.isAppDirectMessageOpen());
        List<DirectMessageTab> tabs = new ArrayList<>(aliceTabs());
        tabs.add(new DirectMessageTab(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, "Direct Messages"));
        assertEquals(tabs, chat.tabs);
        assertEquals(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, chat.selectedTabId);

        chat.onSwitch.accept("w2");
        assertEquals(Optional.of(DirectMessageLocation.in(itSektionen)), model.getOpenDirectMessageLocation());
    }

    @Test
    public void choosingSomeoneInTheListOpensTheTabWithTheNewestMessage() {
        controller.messagePerson(alice);
        model.sendMessage("hej", List.of());
        rail.onOpen.run();

        list.onOpen.accept("2");

        assertTrue(model.isAppDirectMessageOpen());
        assertEquals(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, chat.selectedTabId);
    }

    @Test
    public void anOldDirectMessageOutsideTheWorkspacesGetsItsOwnTabLast() {
        controller.messagePerson(carl);
        carl.addWorkspace(itSektionen);

        controller.messagePerson(carl);

        assertEquals(List.of(new DirectMessageTab("w2", "IT-sektionen"),
                new DirectMessageTab(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID, "Direct Messages")), chat.tabs);
        chat.onSwitch.accept(DirectMessageController.OUTSIDE_WORKSPACES_TAB_ID);
        assertTrue(model.isAppDirectMessageOpen());
    }

    // E.g. yourself, or someone from the user search who isn't in the active workspace.
    @Test
    public void someoneWhoCanNotBeMessagedOpensNothing() {
        profile.onMessage.accept(me.getProfile(tda367));
        profile.onMessage.accept(bob.getProfile(charm));

        assertTrue(model.getActiveDirectMessage().isEmpty());
        assertNull(chat.otherName);
        assertFalse(rail.selected);
    }

    @Test
    public void anUnknownPersonOrTabOpensNothing() {
        list.onOpen.accept("nope");
        chat.onSwitch.accept("nope");

        assertTrue(model.getActiveDirectMessage().isEmpty());
    }

    private static class FakeRail implements DirectMessageButtonDisplay {
        Runnable onOpen;
        boolean selected;

        @Override
        public void setOnOpenDirectMessages(Runnable handler) {
            onOpen = handler;
        }

        @Override
        public void setDirectMessagesSelected(boolean selected) {
            this.selected = selected;
        }
    }

    private static class FakeSidebar implements SidebarModeDisplay {
        boolean showsDirectMessages;
        String accountName;
        Profile profile;

        @Override
        public void showChannelList() {
            showsDirectMessages = false;
        }

        @Override
        public void showDirectMessageList(String accountName) {
            showsDirectMessages = true;
            this.accountName = accountName;
            profile = null;
        }

        @Override
        public void showDirectMessageProfile(Profile profile) {
            this.profile = profile;
        }
    }

    private static class FakeList implements DirectMessageListDisplay {
        List<DirectMessageRow> people;
        String selectedId;
        Consumer<String> onOpen;

        @Override
        public void showDirectMessages(List<DirectMessageRow> people, String selectedId) {
            this.people = people;
            this.selectedId = selectedId;
        }

        @Override
        public void setOnOpenDirectMessage(Consumer<String> handler) {
            onOpen = handler;
        }
    }

    private static class FakeChat implements DirectMessageChatDisplay {
        String otherName;
        ObservableConversation conversation;
        List<DirectMessageTab> tabs;
        String selectedTabId;
        boolean showsNothing;
        Consumer<String> onSwitch;

        @Override
        public void showDirectMessage(String otherName, ObservableConversation conversation,
                                      List<DirectMessageTab> tabs, String selectedTabId) {
            this.otherName = otherName;
            this.conversation = conversation;
            this.tabs = tabs;
            this.selectedTabId = selectedTabId;
            showsNothing = false;
        }

        @Override
        public void setOnSwitchDirectMessageTab(Consumer<String> handler) {
            onSwitch = handler;
        }

        @Override
        public void showNoConversation() {
            showsNothing = true;
        }
    }

    private static class FakeProfile implements ProfileMessageDisplay {
        Consumer<Profile> onMessage;

        @Override
        public void setOnMessage(Consumer<Profile> handler) {
            onMessage = handler;
        }
    }
}
