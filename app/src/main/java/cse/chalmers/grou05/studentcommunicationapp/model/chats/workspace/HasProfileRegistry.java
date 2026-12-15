package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HasProfileRegistry {
    public void addProfile(Profile profile);
    public void removeProfile(Profile profile);
    public Profile getProfile(String profileId);
    public List<Profile> getProfiles();
    public List<String> getTitles();
    public boolean containsProfile(String profile);
    public boolean containsTitle(String title);

}
