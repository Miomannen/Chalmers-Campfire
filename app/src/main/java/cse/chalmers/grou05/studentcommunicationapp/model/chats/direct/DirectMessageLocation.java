package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.Objects;

/**
 * Where a direct message with someone is: in a workspace you share, where you write as your profile there,
 * or outside the workspaces, where you write as your account with its own name.
 * One tab each when the direct messages with someone are open.
 */
public sealed interface DirectMessageLocation {

    /** In a workspace you both are in. */
    record InWorkspace(Workspace workspace) implements DirectMessageLocation {
        public InWorkspace {
            Objects.requireNonNull(workspace, "workspace");
        }
    }

    /** Outside the workspaces, e.g. with someone you share no workspace with. */
    record OutsideWorkspaces() implements DirectMessageLocation {}

    static DirectMessageLocation in(Workspace workspace) {
        return new InWorkspace(workspace);
    }

    static DirectMessageLocation outsideWorkspaces() {
        return new OutsideWorkspaces();
    }
}
