package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores the direct messages of a workspace, at most one for each pair of profiles.
 * Kept apart from the channels, so direct messages are never listed or searched as channels.
 * The workspace checks that the profiles belong to it before calling this.
 */
public class DirectMessageRegistry {
    // In the order they were started.
    private final List<DirectMessage> directMessages = new ArrayList<>();

    /**
     * Returns the direct message between the two profiles, in either order, if one has been started.
     */
    public Optional<DirectMessage> get(Profile profile, Profile other) {
        for (DirectMessage directMessage : directMessages) {
            if (directMessage.isBetween(profile, other)) {
                return Optional.of(directMessage);
            }
        }
        return Optional.empty();
    }

    /**
     * Starts a direct message between the two profiles.
     *
     * @throws IllegalArgumentException if a profile is null, both are the same profile,
     *                                  or the two already have a direct message
     */
    public DirectMessage create(Profile profile, Profile other) {
        if (profile == null || other == null) {
            throw new IllegalArgumentException("profile is null");
        } else if (profile.equals(other)) {
            throw new IllegalArgumentException("Can't start a direct message with yourself");
        } else if (get(profile, other).isPresent()) {
            throw new IllegalArgumentException("The profiles already have a direct message");
        }
        DirectMessage created = new DirectMessage(profile, other);
        directMessages.add(created);
        return created;
    }

    /** The direct messages the profile takes part in, in the order they were started. */
    public List<DirectMessage> getDirectMessages(Profile profile) {
        return directMessages.stream()
                .filter(directMessage -> directMessage.isParticipant(profile))
                .toList();
    }
}
