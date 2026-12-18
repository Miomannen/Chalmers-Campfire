package cse.chalmers.grou05.studentcommunicationapp.model;


import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelMember;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageLocation;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessages;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HandlesWorkspaces;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Model{
    private Account activeAccount;
    /** Every account in the app, so that other people can be found.*/
    private final HandlesAccounts accounts;
    private final HandlesWorkspaces workspaces;
    private Workspace activeWorkspace;
    /** Pinned at the top of the rail, e.g. your student section's workspace. Null if none is.*/
    private Workspace pinnedWorkspace;
    private Channel activeChannel;
    /** Everything about direct messages, and which one is open. Only a channel or a direct message is open at
     * a time, never both, which this class makes sure of.*/
    private final DirectMessages directMessages;
    /** True while the direct messages are shown instead of a workspace, e.g. so the people search finds everyone.*/
    private boolean showsDirectMessages = false;
    /** The channel that was last open in each workspace, so switching back returns to it.*/
    private final Map<Workspace, Channel> lastChannels = new HashMap<>();
    private final List<WorkspacesListener> workspacesListeners = new CopyOnWriteArrayList<>();
    private final List<ChannelMembersListener> channelMembersListeners = new CopyOnWriteArrayList<>();

    /** With no other accounts: only the given one is known.*/
    public Model(Account account){
        this(account, new AccountDirectory(), new WorkspaceDirectory(List.of()));
        accounts.addAccount(account);
    }

    /** {@link accounts} is every {@link Account} in the app, the given one included or not.*/
    public Model(Account account, HandlesAccounts accounts, HandlesWorkspaces workspaces){
        this(account, accounts, workspaces, new DirectMessageRegistry());
    }

    /**
     * @param accounts every account in the app, the given one included or not
     * @param workspaces every workspace in the app
     * @param outsideWorkspaces every direct message in the app outside the workspaces
     */
    public Model(Account account, HandlesAccounts accounts, HandlesWorkspaces workspaces,
                 DirectMessageRegistry outsideWorkspaces){
        this.workspaces = Objects.requireNonNull(workspaces);

        activeAccount = account;
        this.accounts = Objects.requireNonNull(accounts);
        this.directMessages = new DirectMessages(account, accounts, outsideWorkspaces);

        /** Starts in the first workspace of the list*/
        activeWorkspace = (new ArrayList<Workspace>(activeAccount.getAllWorkspaces().keySet())).getFirst();
        activeChannel = null;
    }

    // for UserSearchControllerTest
    public Model(Account account, HandlesAccounts accounts){
        this(account, accounts, new WorkspaceDirectory());
    }

    public List<Workspace> getWorkspaces(){
        return List.copyOf(activeAccount.getAllWorkspaces().keySet());
    }
    public Workspace getActiveWorkspace(){
        return activeWorkspace;
    }

    public List<Workspace> searchWorkspaces(String query){
        return workspaces.searchWorkspaces(query);
    }

    public void selectWorkspace(Workspace workspace){
        if(Objects.equals(activeWorkspace.getId(), workspace.getId())){
            showsDirectMessages = false;
            // Choosing the active workspace again, e.g. after the direct messages, closes the direct message.
            if (directMessages.getOpen().isPresent()) {
                directMessages.close();
                notifyChannelMembersChanged();
            }
            return;
        } else if (activeAccount.getAllWorkspaces().containsKey(workspace)){
            /// note: this will fail if we ever check against a copy of the object
            activeWorkspace = workspace;
            activeChannel = null;
            showsDirectMessages = false;
            directMessages.close();
            notifyChannelMembersChanged();
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " isn't member of workspace " + workspace.getId());
        }
    }

    public void addWorkspace(Workspace workspace){
        workspaces.joinWorkspace(activeAccount, workspace);
        notifyWorkspacesChanged();
    }

    /** Add a newly created workspace to the list of known workspaces*/
    public void addWorkspaceToWorkspaces(Workspace workspace){
        workspaces.addWorkspace(workspace);
    }

    public Workspace createWorkspace(String workspaceName){
        Workspace workspace = workspaces.createWorkspace(activeAccount, workspaceName);
        notifyWorkspacesChanged();
        return workspace;
    }

    /**
     * Leaves the workspace: the active account's profile in it is removed, and so is its access to the channels.
     * If it was the active workspace, the first remaining workspace becomes active.
     *
     * @throws IllegalArgumentException if the active account is not a member of the workspace
     * @throws IllegalStateException if it is the last workspace, so that there is always an active workspace
     */
    public void leaveWorkspace(Workspace workspace){
        if (workspace == null || !getWorkspaces().contains(workspace)) {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " isn't member of the workspace");
        } else if (!canLeaveWorkspace()) {
            throw new IllegalStateException("The last workspace can't be left");
        }
        activeAccount.removeWorkspace(workspace);
        lastChannels.remove(workspace);
        if (workspace.equals(pinnedWorkspace)) {
            pinnedWorkspace = null;
        }
        boolean directMessageWasThere = isDirectMessageOpenIn(workspace);
        boolean openChanges = workspace.equals(activeWorkspace) || directMessageWasThere;
        if (directMessageWasThere) {
            directMessages.close();
        }
        if (workspace.equals(activeWorkspace)) {
            activeWorkspace = getWorkspaces().getFirst();
            activeChannel = null;
            directMessages.close();
        }
        if (openChanges) {
            notifyChannelMembersChanged();
        }
        notifyWorkspacesChanged();
    }

    /** Tells if a workspace can be left, which it can't if it is the active account's only one. */
    public boolean canLeaveWorkspace(){
        return getWorkspaces().size() > 1;
    }

    /** Only changes the order, the active workspace and channel stay the same.*/
    public void moveWorkspace(Workspace workspace, int newIndex){
        if (workspace != null && workspace.equals(pinnedWorkspace)) {
            throw new IllegalArgumentException("The pinned workspace can't be moved");
        }
        // The pinned workspace stays first, so nothing can be moved above it.
        int firstFree = pinnedWorkspace == null ? 0 : 1;
        activeAccount.moveWorkspace(workspace, Math.max(newIndex, firstFree));
        notifyWorkspacesChanged();
    }

    /** The workspace pinned at the top of the rail, e.g. your student section's. Empty if none is. */
    public Optional<Workspace> getPinnedWorkspace(){
        return Optional.ofNullable(pinnedWorkspace);
    }

    /**
     * Pins the workspace at the top of the rail, under the direct messages. It is moved first in
     * {@link #getWorkspaces()} and can't be moved after that. Only one workspace is pinned at a time.
     *
     * @param workspace the workspace to pin, or null to pin none
     * @throws IllegalArgumentException if the active account isn't a member of it
     */
    public void setPinnedWorkspace(Workspace workspace){
        if (workspace != null && !getWorkspaces().contains(workspace)) {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " isn't member of the workspace");
        }
        pinnedWorkspace = workspace;
        if (workspace != null) {
            activeAccount.moveWorkspace(workspace, 0);
        }
        notifyWorkspacesChanged();
    }

    public void addWorkspacesListener(WorkspacesListener listener){
        workspacesListeners.add(Objects.requireNonNull(listener));
    }

    public void removeWorkspacesListener(WorkspacesListener listener){
        workspacesListeners.remove(listener);
    }

    private void notifyWorkspacesChanged(){
        // One unmodifiable list, so it's safe to share between the listeners.
        List<Workspace> workspaces = getWorkspaces();
        for (WorkspacesListener listener : workspacesListeners){
            listener.onWorkspacesChanged(workspaces);
        }
    }

    public Account getActiveAccount(){
        return activeAccount;
    }

    /** Other people whose name or email contains the query. The active account is never in the results.*/
    public List<Account> searchAccounts(String query){
        return accounts.searchAccounts(query, activeAccount);
    }

    /** The active account's workspaces that the other account is also a member of, in the active account's order.*/
    public List<Workspace> getSharedWorkspaces(Account other){
        return directMessages.sharedWorkspaces(other);
    }

    /**
     * The profile of another account to show, e.g. when they are clicked in the user search.
     * Every workspace has its own profile, so it is their profile in the active workspace if they are in it,
     * otherwise in the first workspace you share, otherwise in their own first workspace.
     *
     * @return the profile, or empty if the account isn't in any workspace
     */
    public Optional<Profile> getProfileToShow(Account other){
        Set<Workspace> theirs = other.getAllWorkspaces().keySet();
        if (theirs.contains(activeWorkspace)) {
            return Optional.of(other.getProfile(activeWorkspace));
        }
        return getSharedWorkspaces(other).stream().findFirst()
                .or(() -> theirs.stream().findFirst())
                .map(other::getProfile);
    }

    /** The account's profile in the active workspace. Read it when it's needed instead of storing it,
     * since it changes when the workspace does. */
    public Profile getActiveProfile(){
        return activeAccount.getProfile(activeWorkspace);
    }

    /** Saves the profile settings of the active profile and account all at once. Everything is checked
     * before anything is changed, so if one value is invalid nothing is saved.
     * The email is only changed if it differs, otherwise an account without an email ("")
     * couldn't save its other settings.*/
    public void saveProfileSettings(String displayName, String email, List<String> titles){
        if (isAppDirectMessageOpen()) {
            throw new IllegalStateException("Outside the workspaces you are your account, whose name can't be changed");
        }
        Profile profile = getCurrentProfile();
        String name = Profile.checkName(displayName);
        List<String> checkedTitles = Profile.checkTitles(titles);
        boolean emailChanged = !Objects.equals(email == null ? null : email.strip(), activeAccount.getEmail());
        String checkedEmail = emailChanged ? activeAccount.checkEmail(email) : activeAccount.getEmail();

        profile.setName(name);
        profile.setTitles(checkedTitles);
        if (emailChanged) {
            activeAccount.setEmail(checkedEmail);
        }
        // The name and titles are shown in the member list.
        notifyChannelMembersChanged();
    }

    public Channel getActiveChannel(){
        return activeChannel;
    }

    public List<Channel> getChannels(){
        return List.copyOf(activeWorkspace.getAllChannels());
    }


    public Channel createChannel(String name, boolean isPublic, List<Profile> invitees){
        return activeWorkspace.createChannel(getActiveProfile(), name, isPublic, invitees);
    }

    /** Only the channels the active profile has joined or been invited to, in the workspace's order.*/public List<Channel> getAccessibleChannels(){
        Profile profile = getActiveProfile();
        return activeWorkspace.getAllChannels().stream()
                .filter(channel -> activeWorkspace.hasProfileAccess(profile, channel))
                .toList();
    }

    /** The channels in the active workspace the active profile may see and whose name contains the query.*/
    public List<Channel> searchChannels(String query){
        return activeWorkspace.searchChannels(getActiveProfile(), query);
    }

    /** Joins a public channel in the active workspace. {@link Workspace} and {@link cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess} check the rules,
     * e.g. that private channels need an invite.*/
    public void joinChannel(Channel channel){
        activeWorkspace.joinChannel(getActiveProfile(), channel);
        notifyChannelMembersChanged();
    }

    /**
     * Leaves a channel in the active workspace. If it was the open channel, no channel is open afterwards.
     * The workspace deletes a private channel when its last member leaves.
     */
    public void leaveChannel(Channel channel){
        activeWorkspace.leaveChannel(getActiveProfile(), channel);
        if (channel == activeChannel) {
            activeChannel = null;
        }
        notifyChannelMembersChanged();
    }

    /** Tells if the active profile is the only member left in the channel. */
    public boolean isLastMember(Channel channel){
        return activeWorkspace.isLastMember(getActiveProfile(), channel);
    }

    /** The last open channel in the active workspace. Empty if none has been open or the access is gone.*/
    public Optional<Channel> getLastChannel(){
        return Optional.ofNullable(lastChannels.get(activeWorkspace))
                .filter(channel -> getAccessibleChannels().contains(channel));
    }

    public void selectChannel(Channel channel) {
        if(
                activeWorkspace.hasProfileAccess(getActiveProfile(), channel)
        ){
            activeChannel = channel;
            directMessages.close();
            lastChannels.put(activeWorkspace, channel);
            notifyChannelMembersChanged();
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " doesn't have access to channel " + channel.getId());
        }
    }

    /**
     * Sends a message to the open channel or direct message, from the active profile.
     *
     * @throws IllegalStateException if nothing is open
     * @throws IllegalArgumentException if the message is empty, or the active profile can't post in the open channel
     */
    public void sendMessage(String text, List<Attachment> attachments){
        Optional<DirectMessage> openDirectMessage = directMessages.getOpen();
        if (openDirectMessage.isPresent()) {
            // From your profile where the direct message is, which can be another workspace than the active one.
            openDirectMessage.get().getChatlog().addMessage(new Message(text, directMessages.myProfileInOpen(), attachments));
            return;
        }
        Profile sender = getActiveProfile();
        if (activeChannel == null) {
            throw new IllegalStateException("No channel or direct message is open");
        } else if (!activeWorkspace.canPost(sender, activeChannel)) {
            throw new IllegalArgumentException("Can't post to channel");
        } else {
            activeChannel.getChatlog().addMessage(new Message(text, sender, attachments));
        }
    }

    /**
     * Your profile where you are now: in the open direct message's workspace, which can be another than
     * the active one, otherwise in the active workspace. The profile settings show and save this one.
     */
    public Profile getCurrentProfile(){
        return directMessages.getOpen().isPresent() ? directMessages.myProfileInOpen() : getActiveProfile();
    }

    /** Tells if a channel or a direct message is open, so that there is somewhere to send messages. */
    public boolean hasOpenConversation(){
        return activeChannel != null || directMessages.getOpen().isPresent();
    }

    // --- direct messages, see DirectMessages ---

    /** The open direct message, or empty if none is open, e.g. because a channel is. */
    public Optional<DirectMessage> getActiveDirectMessage(){
        return directMessages.getOpen();
    }

    /** Where the open direct message is, or empty if none is open. */
    public Optional<DirectMessageLocation> getOpenDirectMessageLocation(){
        return directMessages.getOpenLocation();
    }

    /** True while a direct message outside the workspaces is open. */
    public boolean isAppDirectMessageOpen(){
        return getOpenDirectMessageLocation()
                .map(location -> location instanceof DirectMessageLocation.OutsideWorkspaces)
                .orElse(false);
    }

    /** Tells if the active profile can start a direct message with the profile: someone else in the active workspace. */
    public boolean canMessage(Profile profile){
        return profile != null
                && !profile.equals(getActiveProfile())
                && activeWorkspace.containsProfile(profile.getId());
    }

    /**
     * Everyone the active account has direct messages with, in its workspaces and outside them, each once,
     * like the list of people in Discord. The one with the newest message comes first.
     */
    public List<Account> getDirectMessageContacts(){
        return directMessages.contacts();
    }

    /** Everyone the active account has direct messages with in the workspace. Shown under its channels. */
    public List<Account> getDirectMessageContactsIn(Workspace workspace){
        return directMessages.contactsIn(workspace);
    }

    /** Where you can have direct messages with the other account, one tab each, see {@link DirectMessages#locationsWith}. */
    public List<DirectMessageLocation> getDirectMessageLocations(Account other){
        return directMessages.locationsWith(other);
    }

    /** Where to open the direct messages with the other account first, see {@link DirectMessages#newestLocationWith}. */
    public DirectMessageLocation getNewestDirectMessageLocation(Account other){
        return directMessages.newestLocationWith(other);
    }

    /** Tells if there is a tab outside the workspaces with the other account, see {@link DirectMessages#hasOutsideWorkspaces}. */
    public boolean hasAppDirectMessageTab(Account other){
        return directMessages.hasOutsideWorkspaces(other);
    }

    /**
     * Opens the direct message with the other account at the location, and starts it the first time.
     * No channel is open while it is. The active workspace stays the same.
     *
     * @throws IllegalArgumentException if it is the active account itself, or in a workspace you don't share
     */
    public DirectMessage openDirectMessage(Account other, DirectMessageLocation location){
        DirectMessage directMessage = directMessages.open(other, location);
        activeChannel = null;
        notifyChannelMembersChanged();
        return directMessage;
    }

    /** Opens the direct message with the other account in a workspace you share. */
    public DirectMessage openDirectMessage(Account other, Workspace workspace){
        return openDirectMessage(other, DirectMessageLocation.in(workspace));
    }

    /** Opens the direct message with the other account outside the workspaces, where you write as your account. */
    public DirectMessage openAppDirectMessage(Account other){
        return openDirectMessage(other, DirectMessageLocation.outsideWorkspaces());
    }

    /** The account a profile belongs to, e.g. someone clicked in the member list. */
    public Optional<Account> accountOf(Profile profile){
        return accounts.getAccountOf(profile);
    }

    /**
     * Closes the open channel or direct message, e.g. when the direct messages are shown
     * before someone is chosen. The last open channel is still remembered.
     */
    public void closeOpenConversation(){
        activeChannel = null;
        directMessages.close();
        notifyChannelMembersChanged();
    }

    private boolean isDirectMessageOpenIn(Workspace workspace){
        return getOpenDirectMessageLocation()
                .map(location -> location instanceof DirectMessageLocation.InWorkspace in && in.workspace().equals(workspace))
                .orElse(false);
    }

    // --- people search ---

    /** The people in the active workspace whose name or email contains the query, not the active account. */
    public List<Account> searchPeopleInActiveWorkspace(String query){
        return searchAccounts(query).stream()
                .filter(account -> account.getAllWorkspaces().containsKey(activeWorkspace))
                .toList();
    }

    /**
     * Everyone in the app whose name or email contains the query, not the active account.
     * Those you share a workspace with come first, then the others, each group in the directory's order.
     */
    public List<Account> searchAllPeople(String query){
        return searchAccounts(query).stream()
                .sorted(Comparator.comparing((Account account) -> getSharedWorkspaces(account).isEmpty()))
                .toList();
    }

    // --- the direct messages instead of a workspace ---

    /**
     * True while the direct messages are shown instead of a workspace. The only place this is decided:
     * the rail, the sidebar and the people search all follow it.
     */
    public boolean isShowingDirectMessages(){
        return showsDirectMessages;
    }

    /**
     * Shows the direct messages instead of a workspace, with nothing open, until a workspace is chosen again
     * ({@link #selectWorkspace}). The active workspace stays the same.
     */
    public void showDirectMessages(){
        showsDirectMessages = true;
        closeOpenConversation();
    }

    /**
     * The members of the open channel with their roles, admins first and then by name.
     *
     * While a direct message is open, it is the two in it.
     *
     * @return the members, or an empty list if nothing is open
     */
    public List<ChannelMember> getActiveChannelMembers(){
        // A direct message is only you and one more, so it has no member list.
        if (directMessages.getOpen().isPresent()) {
            return List.of();
        }
        if (activeChannel == null) {
            return List.of();
        }
        return activeWorkspace.getMembers(activeChannel);
    }

    /** The listener is told every time the members of the open channel may have changed. */
    public void addChannelMembersListener(ChannelMembersListener listener){
        channelMembersListeners.add(Objects.requireNonNull(listener));
    }

    public void removeChannelMembersListener(ChannelMembersListener listener){
        channelMembersListeners.remove(listener);
    }

    // Called after anything that can change who is in the open channel, or how they are shown:
    // opening another channel or workspace, joining or leaving, and changing your name or titles.
    private void notifyChannelMembersChanged(){
        List<ChannelMember> members = getActiveChannelMembers();
        for (ChannelMembersListener listener : channelMembersListeners){
            listener.onChannelMembersChanged(members);
        }
    }
}
