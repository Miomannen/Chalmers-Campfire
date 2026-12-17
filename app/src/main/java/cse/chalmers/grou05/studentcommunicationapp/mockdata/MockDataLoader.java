package cse.chalmers.grou05.studentcommunicationapp.mockdata;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HandlesWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Builds the app's starting data from a JSON mock database, until there is a real database.
 * Everything is built through the model's own methods (joining, inviting, promoting, posting),
 * so the mock data follows the same rules as the app, e.g. only members can post in a channel.
 * A mistake in the file, e.g. an id that doesn't exist, stops the loading with a message that says where.
 */
public final class MockDataLoader {
    /** The bundled mock database, next to this class in the resources. */
    public static final String DEFAULT_FILE = "mock-data.json";

    private static final Gson GSON = new Gson();

    private MockDataLoader() {}

    /**
     * What the app starts with.
     *
     * @param loggedIn the account the app starts as
     * @param accounts every account, the logged-in one included
     * @param workspaces every workspace, also those the logged-in account isn't in
     */
    public record LoadedData(Account loggedIn, HandlesAccounts accounts, HandlesWorkspaces workspaces) {}

    /** Loads the bundled mock-data.json. */
    public static LoadedData loadDefault() {
        try (InputStream in = MockDataLoader.class.getResourceAsStream(DEFAULT_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Couldn't find " + DEFAULT_FILE + " in the resources");
            }
            return load(new InputStreamReader(in, StandardCharsets.UTF_8), LocalDateTime.now());
        } catch (IOException e) {
            throw new UncheckedIOException("Couldn't read " + DEFAULT_FILE, e);
        }
    }

    /** Loads mock data from a JSON string, e.g. in tests. */
    public static LoadedData load(String json, LocalDateTime now) {
        return load(new StringReader(json), now);
    }

    /**
     * Loads mock data from JSON.
     *
     * @param now the time the messages' minutesAgo are counted back from
     * @throws IllegalArgumentException if the JSON is invalid or doesn't fit together, e.g. an unknown account id
     */
    public static LoadedData load(Reader json, LocalDateTime now) {
        MockData data;
        try {
            data = GSON.fromJson(json, MockData.class);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("The mock data isn't valid JSON: " + e.getMessage(), e);
        }
        if (data == null) {
            throw new IllegalArgumentException("The mock data is empty");
        }
        return build(data, now);
    }

    private static LoadedData build(MockData data, LocalDateTime now) {
        HandlesAccounts accounts = new AccountDirectory();
        for (MockData.AccountData account : listOf(data.accounts())) {
            accounts.addAccount(account.email() == null || account.email().isBlank()
                    ? new MainAccount(account.id(), account.name())
                    : new MainAccount(account.id(), account.name(), account.email()));
        }

        List<Workspace> workspaces = new ArrayList<>();
        for (MockData.WorkspaceData workspaceData : listOf(data.workspaces())) {
            workspaces.add(buildWorkspace(workspaceData, accounts, now));
        }

        Account loggedIn = account(accounts, data.loggedInAccount(), "loggedInAccount");
        if (loggedIn.getAllWorkspaces().isEmpty()) {
            throw new IllegalArgumentException("The logged-in account " + loggedIn.getId() + " has to be in a workspace");
        }
        return new LoadedData(loggedIn, accounts, new WorkspaceDirectory(workspaces));
    }

    private static Workspace buildWorkspace(MockData.WorkspaceData data, HandlesAccounts accounts, LocalDateTime now) {
        Workspace workspace = new Workspace(data.id(), data.name());
        String where = "workspace " + data.name();
        for (MockData.MemberData member : listOf(data.members())) {
            Account account = account(accounts, member.account(), where);
            account.addWorkspace(workspace);
            Profile profile = account.getProfile(workspace);
            if (member.displayName() != null) {
                profile.setName(member.displayName());
            }
            profile.setTitles(listOf(member.titles()));
        }
        for (MockData.ChannelData channel : listOf(data.channels())) {
            String channelWhere = where + ", channel " + channel.name();
            try {
                buildChannel(channel, workspace, accounts, channelWhere, now);
            } catch (IllegalArgumentException e) {
                // The model's own errors, e.g. a name that isn't allowed, get told where in the file they are.
                throw e.getMessage() != null && e.getMessage().startsWith(channelWhere)
                        ? e : new IllegalArgumentException(channelWhere + ": " + e.getMessage(), e);
            }
        }
        return workspace;
    }

    // The creator makes the channel and is its first admin. Public channels are joined, private ones need an invite.
    private static void buildChannel(MockData.ChannelData data, Workspace workspace, HandlesAccounts accounts,
                                     String where, LocalDateTime now) {
        Profile creator = profile(accounts, data.creator(), workspace, where);
        Channel channel = workspace.createChannel(creator, data.name(), data.isPublic());

        // A set, so the creator or someone written twice is only added once.
        Set<String> members = new LinkedHashSet<>(listOf(data.members()));
        members.remove(data.creator());
        for (String member : members) {
            Profile profile = profile(accounts, member, workspace, where);
            if (data.isPublic()) {
                workspace.joinChannel(profile, channel);
            } else {
                workspace.inviteToChannel(creator, profile, channel);
            }
        }
        for (String admin : listOf(data.admins())) {
            if (!admin.equals(data.creator())) {
                workspace.promoteToAdmin(creator, profile(accounts, admin, workspace, where), channel);
            }
        }
        for (MockData.MessageData message : listOf(data.messages())) {
            Profile sender = profile(accounts, message.from(), workspace, where);
            if (!workspace.hasProfileAccess(sender, channel)) {
                throw new IllegalArgumentException(where + ": " + message.from() + " isn't a member and can't post");
            }
            channel.getChatlog().addMessage(
                    new Message(message.text(), sender, List.of(), now.minusMinutes(message.minutesAgo())));
        }
    }

    private static Account account(HandlesAccounts accounts, String id, String where) {
        try {
            return accounts.getAccount(Objects.requireNonNull(id));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(where + ": there is no account with id " + id, e);
        }
    }

    private static Profile profile(HandlesAccounts accounts, String accountId, Workspace workspace, String where) {
        Account account = account(accounts, accountId, where);
        if (!account.getAllWorkspaces().containsKey(workspace)) {
            throw new IllegalArgumentException(where + ": account " + accountId + " isn't a member of the workspace");
        }
        return account.getProfile(workspace);
    }

    private static <T> List<T> listOf(List<T> list) {
        return list == null ? List.of() : list;
    }
}
