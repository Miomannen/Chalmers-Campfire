package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * The logged-in account's direct messages, in its workspaces and outside them, and which one is open.
 * Split from Model, which uses this for everything about direct messages and keeps a channel and a direct
 * message from being open at the same time.
 * <p>
 * The direct messages in a workspace are kept by the workspace, those outside the workspaces by the app
 * (given to the constructor), like the accounts and workspaces. Outside the workspaces everyone is their
 * {@link Account#getAccountProfile() account profile}.
 */
public class DirectMessages {
    private final Account me;
    /** Every account in the app, so the person behind a profile can be found.*/
    private final HandlesAccounts accounts;
    private final DirectMessageRegistry outsideWorkspaces;
    private DirectMessage open;
    private DirectMessageLocation openLocation;

    /**
     * @param me the logged-in account
     * @param accounts every account in the app
     * @param outsideWorkspaces every direct message in the app outside the workspaces
     */
    public DirectMessages(Account me, HandlesAccounts accounts, DirectMessageRegistry outsideWorkspaces) {
        this.me = Objects.requireNonNull(me);
        this.accounts = Objects.requireNonNull(accounts);
        this.outsideWorkspaces = Objects.requireNonNull(outsideWorkspaces);
    }

    // --- what is open ---

    /** The open direct message, or empty if none is. */
    public Optional<DirectMessage> getOpen() {
        return Optional.ofNullable(open);
    }

    /** Where the open direct message is, or empty if none is open. */
    public Optional<DirectMessageLocation> getOpenLocation() {
        return Optional.ofNullable(openLocation);
    }

    public void close() {
        open = null;
        openLocation = null;
    }

    /**
     * Opens the direct message with the other account at the location, and starts it the first time.
     *
     * @throws IllegalArgumentException if it is the logged-in account itself, or in a workspace you don't share
     */
    public DirectMessage open(Account other, DirectMessageLocation location) {
        if (other == null || other.equals(me)) {
            throw new IllegalArgumentException("Can only message someone else");
        }
        DirectMessage directMessage = switch (Objects.requireNonNull(location)) {
            case DirectMessageLocation.InWorkspace in -> {
                if (!sharedWorkspaces(other).contains(in.workspace())) {
                    throw new IllegalArgumentException("Can only message someone in a workspace you share");
                }
                yield in.workspace().getOrCreateDirectMessage(me.getProfile(in.workspace()), other.getProfile(in.workspace()));
            }
            case DirectMessageLocation.OutsideWorkspaces outside -> {
                Profile mine = me.getAccountProfile();
                Profile theirs = other.getAccountProfile();
                yield outsideWorkspaces.get(mine, theirs).orElseGet(() -> outsideWorkspaces.create(mine, theirs));
            }
        };
        open = directMessage;
        openLocation = location;
        return directMessage;
    }

    /**
     * Your profile in the open direct message: in its workspace, or your account's outside the workspaces.
     *
     * @throws IllegalStateException if none is open
     */
    public Profile myProfileInOpen() {
        if (openLocation == null) {
            throw new IllegalStateException("No direct message is open");
        }
        return myProfileAt(openLocation);
    }

    // --- who and where ---

    /** Your workspaces that the other account is also in, in your order. */
    public List<Workspace> sharedWorkspaces(Account other) {
        Set<Workspace> theirs = other.getAllWorkspaces().keySet();
        return me.getAllWorkspaces().keySet().stream()
                .filter(theirs::contains)
                .toList();
    }

    /**
     * Where you can have direct messages with the other account, one tab each: the workspaces you share,
     * and outside the workspaces last if you share none or already have a direct message there.
     */
    public List<DirectMessageLocation> locationsWith(Account other) {
        List<DirectMessageLocation> locations = new ArrayList<>();
        sharedWorkspaces(other).forEach(workspace -> locations.add(DirectMessageLocation.in(workspace)));
        if (hasOutsideWorkspaces(other)) {
            locations.add(DirectMessageLocation.outsideWorkspaces());
        }
        return locations;
    }

    /**
     * Tells if there is a tab outside the workspaces with the other account: always when you share no workspace,
     * otherwise once such a direct message has been started, e.g. from the people search.
     */
    public boolean hasOutsideWorkspaces(Account other) {
        return sharedWorkspaces(other).isEmpty()
                || outsideWorkspaces.get(me.getAccountProfile(), other.getAccountProfile()).isPresent();
    }

    /**
     * Where to open the direct messages with the other account first: where the newest message is,
     * otherwise the first workspace you share, otherwise outside the workspaces.
     */
    public DirectMessageLocation newestLocationWith(Account other) {
        DirectMessageLocation newest = null;
        LocalDateTime newestTime = null;
        for (DirectMessageLocation location : locationsWith(other)) {
            Optional<DirectMessage> directMessage = find(other, location);
            if (directMessage.isPresent()) {
                LocalDateTime time = latestTime(directMessage.get());
                if (newestTime == null || time.isAfter(newestTime)) {
                    newest = location;
                    newestTime = time;
                }
            }
        }
        return newest != null ? newest : locationsWith(other).getFirst();
    }

    /** Everyone you have direct messages with, anywhere, each once, the one with the newest message first. */
    public List<Account> contacts() {
        Map<Account, LocalDateTime> latest = new LinkedHashMap<>();
        for (Workspace workspace : me.getAllWorkspaces().keySet()) {
            Profile mine = me.getProfile(workspace);
            for (DirectMessage directMessage : workspace.getDirectMessages(mine)) {
                accounts.getAccountOf(directMessage.getOther(mine))
                        .ifPresent(other -> latest.merge(other, latestTime(directMessage), DirectMessages::later));
            }
        }
        Profile mine = me.getAccountProfile();
        for (DirectMessage directMessage : outsideWorkspaces.getDirectMessages(mine)) {
            accounts.getAccountOf(directMessage.getOther(mine))
                    .ifPresent(other -> latest.merge(other, latestTime(directMessage), DirectMessages::later));
        }
        return latest.entrySet().stream()
                .sorted(Map.Entry.<Account, LocalDateTime>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .toList();
    }

    /** Everyone you have direct messages with in the workspace, in the order they were started.
     * Empty for a workspace you aren't in, where you have none. */
    public List<Account> contactsIn(Workspace workspace) {
        if (!me.getAllWorkspaces().containsKey(workspace)) {
            return List.of();
        }
        Profile mine = me.getProfile(workspace);
        return workspace.getDirectMessages(mine).stream()
                .map(directMessage -> accounts.getAccountOf(directMessage.getOther(mine)))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<DirectMessage> find(Account other, DirectMessageLocation location) {
        return switch (location) {
            case DirectMessageLocation.InWorkspace in ->
                    in.workspace().getDirectMessage(me.getProfile(in.workspace()), other.getProfile(in.workspace()));
            case DirectMessageLocation.OutsideWorkspaces outside ->
                    outsideWorkspaces.get(me.getAccountProfile(), other.getAccountProfile());
        };
    }

    private Profile myProfileAt(DirectMessageLocation location) {
        return switch (location) {
            case DirectMessageLocation.InWorkspace in -> me.getProfile(in.workspace());
            case DirectMessageLocation.OutsideWorkspaces outside -> me.getAccountProfile();
        };
    }

    private static LocalDateTime later(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    /** A direct message without messages counts as the oldest, so it ends up last.*/
    private static LocalDateTime latestTime(DirectMessage directMessage) {
        List<Message> messages = directMessage.getChatlog().getMessages();
        return messages.isEmpty() ? LocalDateTime.MIN : messages.getLast().getTime();
    }
}
