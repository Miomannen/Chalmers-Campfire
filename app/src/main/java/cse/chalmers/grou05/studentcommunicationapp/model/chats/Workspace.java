package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.HashMap;

public class Workspace {
    private String name;
    private final String id;

    private final List<String> allTitles = new ArrayList<>();
    private final List<Profile> allProfiles = new ArrayList<>();
    private final List<Channel> allChannels = new ArrayList<>();
    private final Map<Profile, Channel> access = new HashMap<>();

    public Workspace(String name) {
        this.name = name;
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
        throw new NoSuchElementException("Profile is not in this Workspace");
    }

    public Channel getChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return channel;
            }
        }
        throw new NoSuchElementException("Channel is not in this Workspace");
    }

    public void addProfile(Profile profile) {
        if (!this.containsProfile(profile.getId())) {
            allProfiles.add(profile);
        } else {
            throw new IllegalArgumentException("Profile is already in this Workspace");
        }
    }

    public void addChannel(Channel channel) {
        if (!this.containsChannel(channel.getId())) {
            allChannels.add(channel);
        } else {
            throw new IllegalArgumentException("Channel is already in this Workspace");
        }
    }

    public void removeProfile(Profile profile) {
        if (this.containsProfile(profile.getId())) {
            allProfiles.remove(profile);
        } else {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        }
    }

    public void removeChannel(Channel channel) {
        if (this.containsChannel(channel.getId())) {
            allChannels.remove(channel);
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
    }

     //Använd Map här från deklareringen
    public boolean hasProfileAccess(Profile profile) {

    }

    public List<Channel> getProfileAccess(Profile profile) {

    }

    public void addProfileAccess(Profile profile, Channel channel) {

    }

    public void removeProfileAccess(Profile profile, Channel channel) {
        
    }

}
