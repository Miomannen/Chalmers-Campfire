package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.Model; //only used as ref for check name
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HasProfileListeners;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasIdName;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.HasIdName;

import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public class Profile extends AbstractHasIdName implements HasProfileListeners {

    private final List<String> titles;
    private final List<ProfileListener> listeners = new ArrayList<>();

    /** The display name in this workspace. The person's real name is in Account.
    // When the profile is created, the name is meant to default to the name from the User the profile belongs to.*/
    public Profile(String name) {
        super(name);
        this.titles = new ArrayList<>();
    }

    /** For creating object from database*/
    public Profile(String id, String name) {
        super(id, name);
        titles = new ArrayList<>();
    }

    /** Surrounding spaces are removed, and a name of only spaces isn't allowed.*/
    @Override
    public void setName(String name){
        super.setName(name);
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
        updateListeners();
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
