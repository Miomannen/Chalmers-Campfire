package cse.chalmers.grou05.studentcommunicationapp.model;


import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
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
    private Channel activeChannel;
    /** The channel that was last open in each workspace, so switching back returns to it.*/
    private final Map<Workspace, Channel> lastChannels = new HashMap<>();
    private final List<WorkspacesListener> workspacesListeners = new CopyOnWriteArrayList<>();

    /** With no other accounts: only the given one is known.*/
    public Model(Account account){
        this(account, new AccountDirectory(), new WorkspaceDirectory(List.of()));
        accounts.addAccount(account);
    }

    /** {@link accounts} is every {@link Account} in the app, the given one included or not.*/
    public Model(Account account, HandlesAccounts accounts, HandlesWorkspaces workspaces){
        this.workspaces = Objects.requireNonNull(workspaces);

        activeAccount = account;
        this.accounts = Objects.requireNonNull(accounts);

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
            return;
        } else if (activeAccount.getAllWorkspaces().containsKey(workspace)){
            /// note: this will fail if we ever check against a copy of the object
            activeWorkspace = workspace;
            activeChannel = null;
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
        if (workspace.equals(activeWorkspace)) {
            activeWorkspace = getWorkspaces().getFirst();
            activeChannel = null;
        }
        notifyWorkspacesChanged();
    }

    /** Tells if a workspace can be left, which it can't if it is the active account's only one. */
    public boolean canLeaveWorkspace(){
        return getWorkspaces().size() > 1;
    }

    /** Only changes the order, the active workspace and channel stay the same.*/
    public void moveWorkspace(Workspace workspace, int newIndex){
        activeAccount.moveWorkspace(workspace, newIndex);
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
        Set<Workspace> theirs = other.getAllWorkspaces().keySet();
        return getWorkspaces().stream()
                .filter(theirs::contains)
                .toList();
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
        Profile profile = getActiveProfile();
        String name = Profile.checkName(displayName);
        List<String> checkedTitles = Profile.checkTitles(titles);
        boolean emailChanged = !Objects.equals(email == null ? null : email.strip(), activeAccount.getEmail());
        String checkedEmail = emailChanged ? activeAccount.checkEmail(email) : activeAccount.getEmail();

        profile.setName(name);
        profile.setTitles(checkedTitles);
        if (emailChanged) {
            activeAccount.setEmail(checkedEmail);
        }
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
            lastChannels.put(activeWorkspace, channel);
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " doesn't have access to channel " + channel.getId());
        }
    }
}