package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;

/**
 * For tests outside this package: a workspace made with a {@link ChannelAccess} the test keeps,
 * e.g. to make someone the first admin of a channel, which the workspace itself never does.
 */
public final class WorkspaceWithAccess {
    private WorkspaceWithAccess() {}

    public static Workspace create(String id, String name, ChannelAccess access) {
        return new Workspace(id, name, access);
    }
}
