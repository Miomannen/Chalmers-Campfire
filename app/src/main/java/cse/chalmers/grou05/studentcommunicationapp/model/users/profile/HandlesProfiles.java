package cse.chalmers.grou05.studentcommunicationapp.model.users.profile;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HandlesProfiles {
    public void addProfile(Profile profile);
    public void removeProfile(Profile profile);
    public Profile getProfile(String profileId);
    public boolean containsProfile(String profile);
    public List<Profile> getProfiles();
    public boolean containsTitle(String title);
    public List<String> getTitles();
    public boolean isSameProfile(Profile profile);
}
