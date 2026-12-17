package cse.chalmers.grou05.studentcommunicationapp.mockdata;

import java.util.List;

/**
 * The contents of mock-data.json, read as it is written, before anything is checked or built.
 * {@link MockDataLoader} turns it into accounts, workspaces, channels and messages.
 * A list that is left out of the file is read as null, so the loader treats null as empty.
 *
 * @param loggedInAccount the id of the account the app starts as
 */
public record MockData(String loggedInAccount, List<AccountData> accounts, List<WorkspaceData> workspaces) {

    /** Someone who uses the app. The email may be left out. */
    public record AccountData(String id, String name, String email) {}

    /**
     * A workspace, the accounts in it, and its channels in the order they are shown.
     * The accounts get the workspace in the order the workspaces are written in the file.
     */
    public record WorkspaceData(String id, String name, List<MemberData> members, List<ChannelData> channels) {}

    /**
     * An account's profile in one workspace.
     *
     * @param displayName the name shown in this workspace, or null for the account's name
     * @param titles e.g. "TA" or "Ordförande", or null for none
     */
    public record MemberData(String account, String displayName, List<String> titles) {}

    /**
     * A channel. The creator is its first admin and is always a member.
     *
     * @param members accounts that joined it, or were invited if it is private. The creator can be left out.
     * @param admins accounts that the creator has made admins, besides the creator
     * @param messages in the order they were sent, oldest first
     */
    public record ChannelData(String name, boolean isPublic, String creator,
                              List<String> members, List<String> admins, List<MessageData> messages) {}

    /**
     * A message, sent some minutes before the app was started, so the chat always looks recent.
     *
     * @param from the account that sent it, which has to be a member of the channel
     */
    public record MessageData(String from, String text, long minutesAgo) {}
}
