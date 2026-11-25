package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.List;
import java.util.ArrayList;

public class Profile {
    private final String id;
    // The display name in this workspace. The person's real name is in Account and can't be changed.
    private String name;
    private final List<String> titles;

    // When the profile is created, the name is meant to default to the name from the User the profile belongs to.
    public Profile(String id, String name) {
        this.id = id;
        this.name = name;
        this.titles = new ArrayList<>();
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
