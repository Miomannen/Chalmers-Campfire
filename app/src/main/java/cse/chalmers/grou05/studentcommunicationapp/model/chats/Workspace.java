package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

public class Workspace {
    private final String id;
    private String name;

    private final List<String> allTitles = new ArrayList<>();
    private final List<Profile> allProfiles = new ArrayList<>();
    private final List<Channel> allChannels = new ArrayList<>();
    // access = vilka kanaler som är sparade på varje profil (de man gått med i eller blivit inbjuden till).
    // det är ett Set och inte en enda Channel, annars skulle varje ny kanal skriva över den förra.
    // alla public-kanaler finns i allChannels, så sökningen går där och inte här.
    private final Map<Profile, Set<Channel>> access = new HashMap<>();

    public Workspace(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public boolean containsTitle(String title) {
        return allTitles.contains(title);
    }

    public List<String> getTitles() {
        return List.copyOf(allTitles);
    }

    public boolean containsProfile(String profileId) {
        for (Profile profile : allProfiles) {
            if (profile.getId().equals(profileId)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return true;
            }
        }
        return false;
    }

    public Profile getProfile(String profileId) {
        for (Profile profile : allProfiles) {
            if (profile.getId().equals(profileId)) {
                return profile;
            }
        }
        throw new NoSuchElementException("No profile with id: " + profileId);
    }

    public Channel getChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return channel;
            }
        }
        throw new NoSuchElementException("No channel with id: " + channelId);
    }

    public void addProfile(Profile profile) {
        if (containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile is already in this workspace");
        }
        allProfiles.add(profile);
    }

    public void addChannel(Channel channel) {
        if (containsChannel(channel.getId())) {
            throw new IllegalArgumentException("Channel is already in this workspace");
        }
        allChannels.add(channel);
    }

    // tar man bort en profil måste den bort ur access också,
    // annars ligger dess sparade kanaler kvar fast profilen inte är med längre.
    public void removeProfile(Profile profile) {
        if (this.containsProfile(profile.getId())) {
            allProfiles.remove(profile);
            access.remove(profile);
        } else {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        }
    }

    // samma sak åt andra hållet: kanalen måste bort från alla profiler som hade sparat den.
    public void removeChannel(Channel channel) {
        if (this.containsChannel(channel.getId())) {
            allChannels.remove(channel);
            for (Set<Channel> channels : access.values()) {
                channels.remove(channel);
            }
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
    }

    public boolean hasProfileAccess(Profile profile, Channel channel) {
        return access.getOrDefault(profile, Set.of()).contains(channel);
    }

    // getOrDefault så att vi får en tom lista i stället för null om profilen inte har några kanaler.
    // List.copyOf gör att ingen kan ändra access genom listan de får tillbaka.
    public List<Channel> getProfileAccess(Profile profile) {
        return List.copyOf(access.getOrDefault(profile, Set.of()));
    }

    // både profilen och kanalen måste finnas i det här workspacet.
    // computeIfAbsent skapar profilens Set första gången den får en kanal, sen läggs kanalen bara till.
    // obs: den här kollar inte public/private, använd joinChannel eller inviteToChannel i stället.
    public void addProfileAccess(Profile profile, Channel channel) {
        if (!allProfiles.contains(profile)) {
            throw new IllegalArgumentException("Profile is not in this workspace");
        }
        if (!allChannels.contains(channel)) {
            throw new IllegalArgumentException("Channel is not in this workspace");
        }
        access.computeIfAbsent(profile, p -> new HashSet<>()).add(channel);
    }

    // public-kanaler: man söker upp kanalen och går med själv.
    // private-kanaler går inte att gå med i själv, där måste man bli inbjuden.
    public void joinChannel(Profile profile, Channel channel) {
        if (!channel.isPublic()) {
            throw new IllegalArgumentException("Private channels require an invite");
        }
        addProfileAccess(profile, channel);
    }

    // private-kanaler: någon som redan har tillgång bjuder in en annan profil.
    // funkar för public-kanaler också, det är ju ofarligt att bjuda in någon dit.
    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel) {
        if (!hasProfileAccess(inviter, channel)) {
            throw new IllegalArgumentException("Only profiles with access to the channel can invite others");
        }
        addProfileAccess(invitee, channel);
    }

    public void removeProfileAccess(Profile profile, Channel channel) {
        Set<Channel> channels = access.get(profile);
        if (channels != null) {
            channels.remove(channel);
        }
    }
}
