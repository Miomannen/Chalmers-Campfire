package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.Model; //only used as ref for check name
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HasProfileListeners;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public class Profile implements HasProfileListeners {
    private final String id;
    /** The display name in this workspace. The person's real name is in Account and can't be changed.*/
    private String name;
    private final List<String> titles;
    private final List<ProfileListener> listeners = new ArrayList<>();

    /** When the profile is created, the name is meant to default to the name from the User the profile belongs to.*/
    public Profile(String id, String name) {
        this.id = id;
        this.name = checkName(name);
        this.titles = new ArrayList<>();
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    /** Surrounding spaces are removed, and a name of only spaces isn't allowed.*/
    public void setName(String newName) {
        this.name = checkName(newName);
        updateListeners();
    }

    public List<String> getTitles() {
        return List.copyOf(titles);
    }

    public void addTitle(String newTitle) {
        String title = checkTitle(newTitle);
        if (titles.contains(title)) {
            throw new IllegalArgumentException("Title already exists for this profile");
        } else {
            titles.add(title);
            updateListeners();
        }
    }

    public void removeTitle(String removeTitle) {
        if (!titles.contains(removeTitle)) {
            throw new IllegalArgumentException("Title does not exist for this profile");
        } else {
            titles.remove(removeTitle);
            updateListeners();
        }
    }

    /** Replaces all titles at once, in the given order. Every title is checked before anything is changed,
     * so if one of them is invalid the profile keeps its old titles.*/
    public void setTitles(List<String> newTitles) {
        List<String> checked = checkTitles(newTitles);
        titles.clear();
        titles.addAll(checked);
    }

    /** The check*-methods are public so that several changes can be checked before any of them is made
     * (see {@link Model#saveProfileSettings}). They throw if the value isn't allowed, otherwise they return it
     * the way it will be stored.*/
    public static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Display name can't be empty");
        }
        return name.strip();
    }

    public static List<String> checkTitles(List<String> titles) {
        if (titles == null) {
            throw new IllegalArgumentException("titles is null");
        }
        List<String> checked = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String title : titles) {
            String t = checkTitle(title);
            if (!seen.add(t)) {
                throw new IllegalArgumentException("The title \"" + t + "\" is added more than once");
            }
            checked.add(t);
        }
        return checked;
    }

    private static String checkTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("A title can't be empty");
        }
        return title.strip();
    }

    @Override
    public void addListener(ProfileListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(ProfileListener listener) {
        listeners.remove(listener);
    }

    private void updateListeners(){
        for (ProfileListener l : listeners){
            l.updateOnProfileChange();
        }
    }
}
