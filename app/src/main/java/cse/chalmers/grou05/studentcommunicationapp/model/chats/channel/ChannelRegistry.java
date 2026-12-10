package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Stores the channels of a workspace and the status of each channel. */
public class ChannelRegistry implements HandlesChannels {
    // LinkedHashMap so that channels are listed in the order they were added.
    private final Map<String, Entry> entries = new LinkedHashMap<>();

    @Override
    public void addChannel(Channel channel) {
        Objects.requireNonNull(channel, "channel");
        String id = Objects.requireNonNull(channel.getId(), "channel id");
        if (containsChannel(id)) {
            throw new IllegalArgumentException("Channel id is already registered: " + id);
        }
        entries.put(id, new Entry(channel));
    }

    @Override
    public boolean containsChannel(String channelId) {
        return  entries.containsKey(channelId);
    }

    @Override
    public Channel getChannel(String channelId) {
        return getEntry(channelId).channel;
    }

    @Override
    public ChannelStatus getStatus(String channelId) {
        return getEntry(channelId).status;
    }

    @Override
    public void archiveChannel(String channelId) {
        changeStatus(channelId, ChannelStatus.ARCHIVED);
    }

    @Override
    public void deleteChannel(String channelId) {
        changeStatus(channelId, ChannelStatus.DELETED);
    }

    @Override
    public List<Channel> getActiveChannels() {
        return channelsWithStatus(ChannelStatus.ACTIVE);
    }

    @Override
    public List<Channel> getArchivedChannels() {
        return channelsWithStatus(ChannelStatus.ARCHIVED);
    }

    // Reads the names from the channels instead of storing them, so that renames are always included.
    @Override
    public boolean isNameTaken(String name) {
        String wanted = normalize(Objects.requireNonNull(name, "name"));
        for (Entry entry : entries.values()) {
            if (entry.status != ChannelStatus.DELETED
                    && normalize(entry.channel.getName()).equals(wanted)) {
                return true;
            }
        }
        return false;
    }

    // Like isNameTaken it reads the current names, so a renamed channel is found by its new name.
    @Override
    public List<Channel> searchActiveChannels(String query) {
        String wanted = normalize(Objects.requireNonNull(query, "query"));
        return getActiveChannels().stream()
                .filter(channel -> normalize(channel.getName()).contains(wanted))
                .toList();
    }

    // One place for how names are compared, so that searching and isNameTaken agree.
    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    private void changeStatus(String channelId, ChannelStatus next) {
        Entry entry = getEntry(channelId);
        if (!entry.status.canChangeTo(next)) {
            throw new IllegalStateException("Cannot change channel from " + entry.status + " to " + next);
        }
        entry.status = next;
    }

    private List<Channel> channelsWithStatus(ChannelStatus status) {
        List<Channel> result = new ArrayList<>();
        for (Entry entry : entries.values()) {
            if (entry.status == status) {
                result.add(entry.channel);
            }
        }
        return List.copyOf(result);
    }

    private Entry getEntry(String channelId) {
        Entry entry = entries.get(channelId);
        if (entry == null) {
            throw new IllegalArgumentException("No channel with id: " + channelId);
        }
        return entry;
    }

    // Keeps a channel and its status together, so that one can never exist without the other.
    private static class Entry {
        private final Channel channel;
        private ChannelStatus status = ChannelStatus.ACTIVE;

        private Entry(Channel channel) {
            this.channel = channel;
        }
    }
}
