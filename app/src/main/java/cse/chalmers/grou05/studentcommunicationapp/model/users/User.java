package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.*;

public class User {
    private final int id;
    private String section;
    private String email;
    private String name;
    private final Map<Workspace, Profile> profiles = new HashMap<>();

    User(String id, String section, String email, String name) {
        this.id = id;
        this.section = section;
        this.email = email;
        this.name = name;
    }

    public String getId() {return this.id;}

    public Profile getProfileFor(Workspace workspace) {
        Profile p = profiles.get(workspace);
        if (p == null) throw new NoSuchElementException("No profile in " + workspace);
        return p;
    }

    public Profile createProfile(Workspace workspace, String name) {
        if (profiles.containsKey(workspace)) 
            throw new IllegalStateException("Profilen finns redan i " + workspace);
        Profile p = new Profile(this, workspace, name);
        profiles.put(workspace, p);
        return p;
    }

    public Collection<Profile> getProfiles() {
        return Collection.unmodifiableCollection(profiles.values())
    }


}
