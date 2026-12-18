package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DirectMessagesTest {
    private final Workspace tda367 = new Workspace("w1", "TDA367");
    private final Workspace charm = new Workspace("w2", "CHARM");
    private final Workspace theirs = new Workspace("w3", "Not yours");
    private final Account me = new MainAccount("1", "Mio");
    private final Account alice = new MainAccount("2", "Alice");
    private final Account carl = new MainAccount("3", "Carl");
    private final DirectMessageRegistry outsideWorkspaces = new DirectMessageRegistry();
    private final DirectMessages directMessages;

    // You and Alice share TDA367 and CHARM. Carl shares no workspace with you.
    DirectMessagesTest() {
        me.addWorkspace(tda367);
        me.addWorkspace(charm);
        alice.addWorkspace(tda367);
        alice.addWorkspace(charm);
        carl.addWorkspace(theirs);
        AccountDirectory accounts = new AccountDirectory();
        for (Account account : List.of(me, alice, carl)) {
            accounts.addAccount(account);
        }
        directMessages = new DirectMessages(me, accounts, outsideWorkspaces);
    }

    private void send(String text) {
        directMessages.getOpen().orElseThrow().getChatlog()
                .addMessage(new Message(text, directMessages.myProfileInOpen()));
    }

    @Test
    public void nothingIsOpenAtFirst() {
        assertTrue(directMessages.getOpen().isEmpty());
        assertTrue(directMessages.getOpenLocation().isEmpty());
        assertThrows(IllegalStateException.class, directMessages::myProfileInOpen);
    }

    @Test
    public void openingInAWorkspaceUsesYourProfileThere() {
        DirectMessage directMessage = directMessages.open(alice, DirectMessageLocation.in(charm));

        assertEquals(Optional.of(directMessage), directMessages.getOpen());
        assertEquals(Optional.of(DirectMessageLocation.in(charm)), directMessages.getOpenLocation());
        assertSame(me.getProfile(charm), directMessages.myProfileInOpen());
        assertSame(directMessage, charm.getDirectMessage(me.getProfile(charm), alice.getProfile(charm)).orElseThrow());
    }

    @Test
    public void openingOutsideTheWorkspacesUsesTheAccountProfilesAndTheAppsRegistry() {
        DirectMessage directMessage = directMessages.open(carl, DirectMessageLocation.outsideWorkspaces());

        assertSame(me.getAccountProfile(), directMessages.myProfileInOpen());
        assertEquals("Mio", directMessages.myProfileInOpen().getName());
        assertSame(directMessage, outsideWorkspaces.get(me.getAccountProfile(), carl.getAccountProfile()).orElseThrow());
    }

    @Test
    public void openingTheSameAgainGivesTheSameDirectMessage() {
        DirectMessage first = directMessages.open(alice, DirectMessageLocation.in(tda367));

        assertSame(first, directMessages.open(alice, DirectMessageLocation.in(tda367)));
        assertNotSame(first, directMessages.open(alice, DirectMessageLocation.in(charm)));
    }

    @Test
    public void youCanNotMessageYourselfOrInAWorkspaceYouDontShare() {
        assertThrows(IllegalArgumentException.class, () -> directMessages.open(me, DirectMessageLocation.outsideWorkspaces()));
        assertThrows(IllegalArgumentException.class, () -> directMessages.open(null, DirectMessageLocation.outsideWorkspaces()));
        assertThrows(IllegalArgumentException.class, () -> directMessages.open(carl, DirectMessageLocation.in(tda367)));
    }

    @Test
    public void closingLeavesNothingOpen() {
        directMessages.open(alice, DirectMessageLocation.in(tda367));

        directMessages.close();

        assertTrue(directMessages.getOpen().isEmpty());
    }

    @Test
    public void theLocationsAreTheSharedWorkspacesAndOutsideThemWhenNeeded() {
        assertEquals(List.of(DirectMessageLocation.in(tda367), DirectMessageLocation.in(charm)),
                directMessages.locationsWith(alice));
        assertEquals(List.of(DirectMessageLocation.outsideWorkspaces()), directMessages.locationsWith(carl));

        directMessages.open(alice, DirectMessageLocation.outsideWorkspaces());

        assertEquals(DirectMessageLocation.outsideWorkspaces(), directMessages.locationsWith(alice).getLast());
    }

    @Test
    public void theNewestLocationIsWhereTheNewestMessageIs() {
        assertEquals(DirectMessageLocation.in(tda367), directMessages.newestLocationWith(alice));
        assertEquals(DirectMessageLocation.outsideWorkspaces(), directMessages.newestLocationWith(carl));

        directMessages.open(alice, DirectMessageLocation.in(charm));
        send("hej");

        assertEquals(DirectMessageLocation.in(charm), directMessages.newestLocationWith(alice));
    }

    @Test
    public void everyoneYouHaveDirectMessagesWithIsListedOnceNewestFirst() {
        directMessages.open(alice, DirectMessageLocation.in(tda367));
        send("first");
        directMessages.open(alice, DirectMessageLocation.in(charm));
        directMessages.open(carl, DirectMessageLocation.outsideWorkspaces());
        send("newest");

        assertEquals(List.of(carl, alice), directMessages.contacts());
        assertEquals(List.of(alice), directMessages.contactsIn(tda367));
        assertEquals(List.of(), directMessages.contactsIn(theirs));
    }
}
