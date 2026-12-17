package cse.chalmers.grou05.studentcommunicationapp.mockdata;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MockDataLoaderTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 17, 12, 0);

    // Alice is in the workspace with a nickname and a title, Bob only by his account.
    // general is public and Bob joined it, secret is private and Bob was invited.
    private static final String SMALL = """
            {
              "loggedInAccount": "a",
              "accounts": [
                { "id": "a", "name": "Alice Andersson", "email": "alice@example.com" },
                { "id": "b", "name": "Bob Berg" },
                { "id": "c", "name": "Carl Carlsson" }
              ],
              "workspaces": [
                {
                  "id": "w1", "name": "Chalmers",
                  "members": [
                    { "account": "a", "displayName": "Ali", "titles": ["TA"] },
                    { "account": "b" },
                    { "account": "c" }
                  ],
                  "channels": [
                    {
                      "name": "general", "isPublic": true, "creator": "a",
                      "members": ["b", "a"], "admins": ["b"],
                      "messages": [
                        { "from": "a", "text": "Hej!", "minutesAgo": 60 },
                        { "from": "b", "text": "Hallå", "minutesAgo": 5 }
                      ]
                    },
                    { "name": "secret", "isPublic": false, "creator": "a", "members": ["b"] }
                  ]
                },
                { "id": "w2", "name": "Other", "members": [ { "account": "c" } ] }
              ]
            }
            """;

    private static Channel channel(Workspace workspace, String name) {
        return workspace.getAllChannels().stream()
                .filter(channel -> channel.getName().equals(name))
                .findFirst().orElseThrow();
    }

    private static String replace(String from, String to) {
        assertTrue(SMALL.contains(from), "the test JSON has changed: " + from);
        return SMALL.replace(from, to);
    }

    @Test
    public void theBundledMockDataLoads() {
        MockDataLoader.LoadedData data = MockDataLoader.loadDefault();

        assertFalse(data.loggedIn().getAllWorkspaces().isEmpty());
        assertTrue(data.accounts().getAccounts().size() > 1);
        assertTrue(data.workspaces().getWorkspaces().size() > 1);
    }

    @Test
    public void accountsAndTheLoggedInAccountAreRead() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);

        assertEquals("a", data.loggedIn().getId());
        assertEquals("alice@example.com", data.loggedIn().getEmail());
        assertEquals("", data.accounts().getAccount("b").getEmail());
        assertEquals(3, data.accounts().getAccounts().size());
    }

    @Test
    public void workspacesAreReadInOrderAndEveryoneGetsTheirOwn() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);

        assertEquals(List.of("Chalmers", "Other"),
                data.workspaces().getWorkspaces().stream().map(Workspace::getName).toList());
        assertEquals(List.of("Chalmers"),
                data.loggedIn().getAllWorkspaces().keySet().stream().map(Workspace::getName).toList());
        assertEquals(2, data.accounts().getAccount("c").getAllWorkspaces().size());
    }

    @Test
    public void profilesGetTheirDisplayNameAndTitles() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);
        Workspace chalmers = data.workspaces().getWorkspace("w1");

        Profile alice = data.loggedIn().getProfile(chalmers);
        assertEquals("Ali", alice.getName());
        assertEquals(List.of("TA"), alice.getTitles());
        assertEquals("Bob Berg", data.accounts().getAccount("b").getProfile(chalmers).getName());
    }

    @Test
    public void publicChannelsAreJoinedAndPrivateOnesNeedAnInvite() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);
        Workspace chalmers = data.workspaces().getWorkspace("w1");
        Profile bob = data.accounts().getAccount("b").getProfile(chalmers);
        Profile carl = data.accounts().getAccount("c").getProfile(chalmers);

        assertTrue(chalmers.hasProfileAccess(bob, channel(chalmers, "general")));
        assertTrue(chalmers.hasProfileAccess(bob, channel(chalmers, "secret")));
        assertFalse(channel(chalmers, "secret").isPublic());
        assertFalse(chalmers.hasProfileAccess(carl, channel(chalmers, "general")));
    }

    @Test
    public void theCreatorAndTheListedAdminsAreAdmins() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);
        Workspace chalmers = data.workspaces().getWorkspace("w1");
        Channel general = channel(chalmers, "general");

        assertTrue(chalmers.isAdmin(data.loggedIn().getProfile(chalmers), general));
        assertTrue(chalmers.isAdmin(data.accounts().getAccount("b").getProfile(chalmers), general));
        assertFalse(chalmers.isAdmin(data.accounts().getAccount("b").getProfile(chalmers), channel(chalmers, "secret")));
    }

    @Test
    public void messagesKeepTheirOrderSenderAndTime() {
        MockDataLoader.LoadedData data = MockDataLoader.load(SMALL, NOW);
        Workspace chalmers = data.workspaces().getWorkspace("w1");
        List<Message> messages = channel(chalmers, "general").getChatlog().getMessages();

        assertEquals(List.of("Hej!", "Hallå"), messages.stream().map(Message::getText).toList());
        assertEquals(data.loggedIn().getProfile(chalmers), messages.getFirst().getSender());
        assertEquals(NOW.minusMinutes(60), messages.getFirst().getTime());
        assertEquals(NOW.minusMinutes(5), messages.get(1).getTime());
    }

    @Test
    public void anUnknownAccountSaysWhereItIs() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MockDataLoader.load(replace("\"members\": [\"b\", \"a\"]", "\"members\": [\"x\"]"), NOW));

        assertTrue(e.getMessage().contains("channel general"), e.getMessage());
        assertTrue(e.getMessage().contains("x"), e.getMessage());
    }

    // Carl is taken out of Chalmers, so he is only in Other, and then put in a channel in Chalmers.
    @Test
    public void someoneOutsideTheWorkspaceCanNotBeAMember() {
        String json = replace("{ \"account\": \"b\" },\n        { \"account\": \"c\" }", "{ \"account\": \"b\" }")
                .replace("\"members\": [\"b\", \"a\"]", "\"members\": [\"b\", \"a\", \"c\"]");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> MockDataLoader.load(json, NOW));
        assertTrue(e.getMessage().contains("isn't a member of the workspace"), e.getMessage());
    }

    @Test
    public void onlyMembersCanPost() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MockDataLoader.load(replace("{ \"from\": \"b\", \"text\": \"Hallå\"", "{ \"from\": \"c\", \"text\": \"Hallå\""), NOW));

        assertTrue(e.getMessage().contains("can't post"), e.getMessage());
    }

    @Test
    public void theLoggedInAccountHasToExistAndBeInAWorkspace() {
        assertThrows(IllegalArgumentException.class,
                () -> MockDataLoader.load(replace("\"loggedInAccount\": \"a\"", "\"loggedInAccount\": \"nobody\""), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> MockDataLoader.load("{ \"loggedInAccount\": \"a\", \"accounts\": [ { \"id\": \"a\", \"name\": \"A\" } ] }", NOW));
    }

    @Test
    public void invalidJsonIsAClearError() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MockDataLoader.load("{ \"accounts\": [ ", NOW));

        assertTrue(e.getMessage().contains("JSON"), e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> MockDataLoader.load("", NOW));
    }
}
