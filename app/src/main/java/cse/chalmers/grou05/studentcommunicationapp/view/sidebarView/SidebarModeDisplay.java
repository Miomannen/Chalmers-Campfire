package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

/** Switches what the sidebar shows: the workspace's channels, or the direct messages. */
public interface SidebarModeDisplay {
    /** The open workspace's name and channels. */
    void showChannelList();

    /**
     * "Direct messages" and the people you have direct messages with. Until one is chosen, the profile card
     * shows your account's own name, since you aren't in any workspace there.
     *
     * @param accountName the name of your account, which can't be changed
     */
    void showDirectMessageList(String accountName);

    /** Shows your profile in the chosen direct message's workspace in the profile card, the one you write as. */
    void showDirectMessageProfile(Profile profile);
}
