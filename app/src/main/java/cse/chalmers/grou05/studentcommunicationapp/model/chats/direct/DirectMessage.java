package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

/**
 * A private conversation between two profiles in the same workspace.
 * Only the two profiles take part, nobody can join or be invited, and it has no name of its own.
 * Profiles are compared by id (equals), since every profile has its own id.
 */
public final class DirectMessage extends AbstractHasId {
    private final Profile first;
    private final Profile second;
    // Its own log, like a channel's, so that two conversations never share messages.
    private final ObservableConversation chatLog = new ChatLog();

    // Package-private: direct messages are only created through the workspace, which checks the profiles.
    DirectMessage(Profile first, Profile second) {
        this.first = first;
        this.second = second;
    }

    public ObservableConversation getChatlog() {
        return chatLog;
    }

    /** Tells if the profile is one of the two in the conversation. */
    public boolean isParticipant(Profile profile) {
        return first.equals(profile) || second.equals(profile);
    }

    /**
     * The other profile in the conversation, e.g. for showing their name.
     *
     * @throws IllegalArgumentException if the profile is not one of the two
     */
    public Profile getOther(Profile profile) {
        if (first.equals(profile)) {
            return second;
        } else if (second.equals(profile)) {
            return first;
        }
        throw new IllegalArgumentException("Profile is not in this direct message");
    }

    // True for the same two profiles in either order.
    boolean isBetween(Profile a, Profile b) {
        return (first.equals(a) && second.equals(b)) || (second.equals(a) && first.equals(b));
    }
}
