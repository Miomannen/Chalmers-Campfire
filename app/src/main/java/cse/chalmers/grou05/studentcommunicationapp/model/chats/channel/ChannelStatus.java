package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

/**
 * Current channel status that members can be assigned to
 * */
public enum ChannelStatus {
    ACTIVE,
    ARCHIVED,
    DELETED;

    public boolean canChangeTo(ChannelStatus next) {
        return switch (this) {
            case ACTIVE -> next == ARCHIVED || next == DELETED;
            case ARCHIVED -> next == DELETED;
            case DELETED -> false;
        };
    }
}
