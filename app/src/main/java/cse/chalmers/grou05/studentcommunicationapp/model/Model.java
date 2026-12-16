package cse.chalmers.grou05.studentcommunicationapp.model;


import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.HandlesAccounts;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Model{
    private Account activeAccount;
    // Every account in the app, so that other people can be found.
    private final HandlesAccounts accounts;
    private Workspace activeWorkspace;
    private Channel activeChannel;
    // The channel that was last open in each workspace, so switching back returns to it.
    private final Map<Workspace, Channel> lastChannels = new HashMap<>();
    private final List<WorkspacesListener> workspacesListeners = new CopyOnWriteArrayList<>();
    private final WorkspaceDirectory workspaces;




    public Model(){
        workspaces = new WorkspaceDirectory();

    // With no other accounts: only the given one is known.
        activeAccount = getPlaceHolderAccount();

        // Starts in the first workspace of the list
        activeWorkspace = (new ArrayList<Workspace>(activeAccount.getAllWorkspaces().keySet())).getFirst();
        activeChannel = null;
    }

    // For tests
    public Model(Account account){
        this(account, new AccountDirectory());
        accounts.addAccount(account);
    }

    // accounts is every account in the app, the given one included or not.
    public Model(Account account, HandlesAccounts accounts){
        workspaces = new WorkspaceDirectory();

        activeAccount = account;
        this.accounts = Objects.requireNonNull(accounts);

        // Starts in the first workspace of the list
        activeWorkspace = (new ArrayList<Workspace>(activeAccount.getAllWorkspaces().keySet())).getFirst();
        activeChannel = null;
    }

    public List<Workspace> getWorkspaces(){
      return List.copyOf(activeAccount.getAllWorkspaces().keySet());
    }
    public Workspace getActiveWorkspace(){
        return activeWorkspace;
    }

    public void selectWorkspace(Workspace workspace){
        if(Objects.equals(activeWorkspace.getId(), workspace.getId())){
            return;
        } else if (activeAccount.getAllWorkspaces().containsKey(workspace)){  /// note: this will fail if we ever check against a copy of the object
            activeWorkspace = workspace;
            activeChannel = null;
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " isn't member of workspace " + workspace.getId());
        }
    }

    public void addWorkspace(Workspace workspace){
        activeAccount.addWorkspace(workspace);
        notifyWorkspacesChanged();
    }

    // Only changes the order, the active workspace and channel stay the same.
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

    // Other people whose name or email contains the query. The active account is never in the results.
    public List<Account> searchAccounts(String query){
        return accounts.searchAccounts(query, activeAccount);
    }

    // The active account's workspaces that the other account is also a member of, in the active account's order.
    public List<Workspace> getSharedWorkspaces(Account other){
        Set<Workspace> theirs = other.getAllWorkspaces().keySet();
        return getWorkspaces().stream()
                .filter(theirs::contains)
                .toList();
    }

    // The account's profile in the active workspace. Read it when it's needed instead of storing it,
    // since it changes when the workspace does.
    public Profile getActiveProfile(){
        return activeAccount.getProfile(activeWorkspace);
    }

    // Saves the profile settings of the active profile and account all at once. Everything is checked
    // before anything is changed, so if one value is invalid nothing is saved.
    // The email is only changed if it differs, otherwise an account without an email ("")
    // couldn't save its other settings.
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

    // Only the channels the active profile has joined or been invited to, in the workspace's order.
    public List<Channel> getAccessibleChannels(){
        Profile profile = getActiveProfile();
        return activeWorkspace.getAllChannels().stream()
                .filter(channel -> activeWorkspace.hasProfileAccess(profile, channel))
                .toList();
    }

    // The channels in the active workspace the active profile may see and whose name contains the query.
    public List<Channel> searchChannels(String query){
        return activeWorkspace.searchChannels(getActiveProfile(), query);
    }

    // Joins a public channel in the active workspace. Workspace and ChannelAccess check the rules,
    // e.g. that private channels need an invite.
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

    // The last open channel in the active workspace. Empty if none has been open or the access is gone.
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

    private  Account getPlaceHolderAccount(){
        Account account = new MainAccount("1", "John Doe");
        for(Workspace w : workspaces.getWorkspaces()){
            account.addWorkspace(w);
            // Being public doesn't give access, so the placeholder profile has to join the channels.
            // Private channels can't be joined, so access is given directly, like an invite would.
            for(Channel c : w.getAllChannels()){
                if (c.isPublic()) {
                    w.joinChannel(account.getProfile(w), c);
                } else {
                    w.addProfileAccess(account.getProfile(w), c);
                }
            }
        }
        return account;
    }
}