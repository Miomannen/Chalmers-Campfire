package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

public class MainAccount implements Account {

    private final String id;
    private final String name;
    private final Map<Workspace, Profile> workspaces;

    public MainAccount(String id, String name) {
        this.id = id;
        this.name = name;
        this.workspaces = new HashMap<>();
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    // workspace är nyckel i mappen, så vi får loopa igenom och jämföra id:n.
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
        return Map.copyOf(workspaces);
    }

    // man får en ny profil för varje workspace man går med i, med kontots namn som startnamn
    // (kan ändras per workspace sen). profilen läggs till i workspacet också,
    // så att kontot och workspacet är överens om vem som är med.
    // id:t är ett UUID så att det blir unikt utan att vi behöver hålla koll på vilka som redan finns.
    @Override
    public void addWorkspace(Workspace workspace) {
        if (workspaces.containsKey(workspace)) {
            throw new IllegalArgumentException("Account is already a member of this workspace");
        }
        Profile profile = new Profile(UUID.randomUUID().toString(), this.name);
        workspaces.put(workspace, profile);
        workspace.addProfile(profile);
    }

    // remove() ger tillbaka profilen som togs bort (eller null om man inte var med),
    // så vi kan ta bort just den profilen ur workspacet också.
    @Override
    public void removeWorkspace(Workspace workspace) {
        Profile profile = workspaces.remove(workspace);
        if (profile == null) {
            throw new IllegalArgumentException("Account is not a member of this workspace");
        }
        workspace.removeProfile(profile);
    }
}
