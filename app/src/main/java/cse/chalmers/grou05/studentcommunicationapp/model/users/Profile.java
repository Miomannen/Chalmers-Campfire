package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.List;
import java.util.ArrayList;
// AI-ÄNDRING (Claude Code) start
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
// AI-ÄNDRING (Claude Code) slut

public class Profile {
    private final String id;
    // The display name in this workspace. The person's real name is in Account and can't be changed.
    private String name;
    private final List<String> titles;

    // AI-ÄNDRING (Claude Code) start
    // Listeners that are told when the name or titles change. Why: the network code must send the
    // new name/titles to the server when they are changed in the profile settings, and this way it
    // finds out without the view or the settings code having to know about the network.
    // CopyOnWriteArrayList, like in ChatLog, so a listener can remove itself while being notified.
    private final List<Runnable> changeListeners = new CopyOnWriteArrayList<>();

    public void addChangeListener(Runnable listener) {
        changeListeners.add(Objects.requireNonNull(listener));
    }

    public void removeChangeListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    private void notifyChanged() {
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }
    // AI-ÄNDRING (Claude Code) slut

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
        notifyChanged(); // AI-ÄNDRING (Claude Code): tell listeners (see changeListeners)
    }

    public List<String> getTitles() {
        return List.copyOf(titles);
    }

    public void addTitle(String newTitle) {
        if (titles.contains(newTitle)) {
            throw new IllegalArgumentException("Title already exists for this profile");
        } else {
            titles.add(newTitle);
            notifyChanged(); // AI-ÄNDRING (Claude Code): tell listeners (see changeListeners)
        }
    }

    public void removeTitle(String removeTitle) {
        if (!titles.contains(removeTitle)) {
            throw new IllegalArgumentException("Title does not exist for this profile");
        } else {
            titles.remove(removeTitle);
            notifyChanged(); // AI-ÄNDRING (Claude Code): tell listeners (see changeListeners)
        }
    }

}
