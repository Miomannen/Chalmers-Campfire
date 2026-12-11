package cse.chalmers.grou05.studentcommunicationapp.model.users.profile;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import java.util.*;

public abstract class AbstractHandlesProfiles implements HandlesProfiles {
    //Uses a LinkedHashMap to return profiles in the same order that they were added
    protected Map<String, Profile> profiles = new LinkedHashMap<>();

    @Override
    public void addProfile(Profile profile){
        if (containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile is already in this workspace");
        }
        profiles.put(profile.getId(), profile);
    }

    @Override
    public Profile getProfile(String profileId) {
        Profile profile = profiles.get(profileId);
        if (profile == null) {
            throw new IllegalArgumentException("No profile with id: " + profileId);
        }
        return profile;
    }

    @Override
    public void removeProfile(Profile profile){
        if (this.containsProfile(profile.getId())) {
            profiles.remove(profile.getId());
        } else {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        }
    }

    @Override
    public boolean containsProfile(String profileId){
        return profiles.containsKey(profileId);
    }

    @Override
    public List<Profile> getProfiles(){
        return List.copyOf(profiles.values());
    }
}
