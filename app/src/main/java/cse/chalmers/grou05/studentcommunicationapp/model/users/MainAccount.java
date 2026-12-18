package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.regex.Pattern;

public class MainAccount extends AbstractHasId implements Account {
    private final String name;
    private String email;
    /** LinkedHashMap keeps the order the workspaces were joined in.*/
    private final Map<Workspace, Profile> workspaces = new LinkedHashMap<>();
    /** Made the first time it is needed, with the account's name.*/
    private Profile accountProfile;

    /** Very simple check: <code>something@something.something</code>
     * Checks for no spaces and the pattern. Good enough to catch typos.*/
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public MainAccount(String name) {
        this.name = name;
        this.email = "";
    }

    // for creating object from database
    public MainAccount(String id, String name) {
        super(id);
        this.name = name;
        this.email = "";
    }

    /** For creating object from database*/
    public MainAccount(String id, String name, String email) {
        super(id);
        this.name = name;
        setEmail(email);
    }


    public String getName(){
        return name;
    }

    @Override
    public String getEmail() {
        return this.email;
    }

    @Override
    public void setEmail(String newEmail) {
        this.email = checkEmail(newEmail);
    }

    /** Surrounding spaces are removed first, so a copied email with a trailing space still works.*/
    @Override
    public String checkEmail(String email) {
        String stripped = email == null ? null : email.strip();
        if (stripped == null || !EMAIL_PATTERN.matcher(stripped).matches()) {
            throw new IllegalArgumentException("Not a valid email address: " + email);
        }
        return stripped;
    }

    /**{@link Workspace} is the key to the folder, so that we can loop through and compare id:s of {@link workspaces}*/
    @Override
    public boolean hasWorkspace(String workspaceId) {
        for (Workspace workspace : workspaces.keySet()) {
            if (workspace.getId().equals(workspaceId)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Profile getProfile(Workspace workspace) {
        Profile profile = workspaces.get(workspace);
        if (profile == null) {
            throw new NoSuchElementException("Account is not a member of this workspace");
        }
        return profile;
    }

    @Override
    public Map<Workspace, Profile> getAllWorkspaces() {
        // Not Map.copyOf, it doesn't keep the order.
        return Collections.unmodifiableMap(new LinkedHashMap<>(workspaces));
    }

    /** You get a new profile for each workspace you join, with the account's name as the initial name
     * (it can be changed per workspace later). The profile is also added to the workspace,
     * so that the account and the workspace agree on who is a member.
     * The id is a UUID so that it's unique without us having to keep track of which ones already exist.*/
    @Override
    public void addWorkspace(Workspace workspace) {
        if (workspaces.containsKey(workspace)) {
            throw new IllegalArgumentException("Account is already a member of this workspace");
        }
        Profile profile = new Profile(this.name);
        workspaces.put(workspace, profile);
        workspace.addProfile(profile);
    }

    /** The order of the map {@link workspaces} is the order of the list, so every {@link Workspace} is put back in the new order.*/
    @Override
    public void moveWorkspace(Workspace workspace, int newIndex) {
        if (!workspaces.containsKey(workspace)) {
            throw new IllegalArgumentException("Account is not a member of this workspace");
        }
        if (newIndex < 0 || newIndex >= workspaces.size()) {
            throw new IndexOutOfBoundsException("No position in the workspace list: " + newIndex);
        }
        List<Workspace> order = new ArrayList<>(workspaces.keySet());
        order.remove(workspace);
        order.add(newIndex, workspace);

        Map<Workspace, Profile> reordered = new LinkedHashMap<>();
        for (Workspace w : order) {
            reordered.put(w, workspaces.get(w));
        }
        workspaces.clear();
        workspaces.putAll(reordered);
    }

    /** {@link removeWorkspace} returns the {@link Profile} that was removed (or null if you weren't a member),
     * so we can remove that exact profile from the {@link Workspace} as well.*/
    @Override
    public void removeWorkspace(Workspace workspace) {
        Profile profile = workspaces.remove(workspace);
        if (profile == null) {
            throw new IllegalArgumentException("Account is not a member of this workspace");
        }
        workspace.removeProfile(profile);
    }

    @Override
    public Profile getAccountProfile() {
        if (accountProfile == null) {
            accountProfile = new Profile(name);
        }
        return accountProfile;
    }

    @Override
    public boolean ownsProfile(Profile profile) {
        return profile != null && (profile.equals(accountProfile) || workspaces.containsValue(profile));
    }
}
