package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.List;
import java.util.ArrayList;

public class Profile {
    private final String id;
    private String name;
    // The name other people see in chats. Starts out the same as the name but can be changed separately.
    private String displayName;
    private final List<String> titles;

    // When the profile is created, the name is meant to default to the name from the User the profile belongs to.
    public Profile(String id, String name) {
        this.id = id;
        this.name = name;
        this.displayName = name;
        this.titles = new ArrayList<>();
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String newDisplayName) {
        if (newDisplayName == null || newDisplayName.isBlank()) {
            throw new IllegalArgumentException("Display name can not be empty");
        }
        this.displayName = newDisplayName;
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

    public List<String> getTitles() {
        return List.copyOf(titles);
    }

    public void addTitle(String newTitle) {
        if (titles.contains(newTitle)) {
            throw new IllegalArgumentException("Title already exists for this profile");
        } else {
            titles.add(newTitle);
        }
    }

    public void removeTitle(String removeTitle) {
        if (!titles.contains(removeTitle)) {
            throw new IllegalArgumentException("Title does not exist for this profile");
        } else {
            titles.remove(removeTitle);
        }
    }

}
