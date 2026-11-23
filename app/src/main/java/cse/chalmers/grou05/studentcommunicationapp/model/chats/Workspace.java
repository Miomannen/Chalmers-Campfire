package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

    }

    public void setName(String newName) {

    }

    public boolean containsTitle(String title) {

    }

    public List<String> getTitles(Integer index) {
        
    }

    public boolean containsProfile(String profileId) {

    }

    public boolean containsChannel(String channelId) {

    }

    public Profile getProfile(String profileId) {

    }

    public Channel getChannel(String channelId) {

    }

    public void addProfile(Profile profile) {

    }

    public void addChannel(Channel channel) {

    }

    public void removeProfile(Profile profile) {

    }

    public void removeChannel(Channel channel) {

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
