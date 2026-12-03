package cse.chalmers.grou05.studentcommunicationapp.model.users.profile;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public abstract class AbstractHandlesProfiles implements HandlesProfiles {
    protected List<Profile> profiles = new ArrayList<>();

    @Override
    public void addProfile(Profile profile){
        if (containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile is already in this workspace");
        }
        profiles.add(profile);
    }

    @Override
    public Profile getProfile(String profileId) {
        for (Profile profile : profiles) {
            if (profile.getId().equals(profileId)) {
                return profile;
            }
        }
        throw new IllegalArgumentException("No profile with id: " + profileId);
    }

    @Override
    public void removeProfile(Profile profile){
        if (this.containsProfile(profile.getId())) {
            profiles.remove(profile);
        } else {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        }
    }

    @Override
    public boolean containsProfile(String profileId){
        for (Profile p : profiles) {
            if (p.getId().equals(profileId)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Profile> getProfiles(){
        return List.copyOf(profiles);
    }

}
