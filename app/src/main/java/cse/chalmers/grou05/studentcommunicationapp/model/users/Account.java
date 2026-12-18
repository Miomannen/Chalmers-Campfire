package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.Map;

public interface Account {
    String getId();
    String getName();
    String getEmail();
    void setEmail(String newEmail);
    /** Throws if the email isn't allowed, otherwise returns it the way setEmail would store it.
     * Lets an email be checked together with other changes before any of them is made.*/
    String checkEmail(String email);
    boolean hasWorkspace(String workspaceId);
    Profile getProfile(Workspace workspace);
    Map<Workspace, Profile> getAllWorkspaces();
    void addWorkspace(Workspace workspace);
    /** Moves the workspace so that it ends up at newIndex in the order of getAllWorkspaces().*/
    void moveWorkspace(Workspace workspace, int newIndex);
    void removeWorkspace(Workspace workspace);

    /**
     * The account's own profile outside the workspaces, with the account's name, which can't be changed.
     * Used e.g. in direct messages with someone you share no workspace with. Always the same profile.
     */
    Profile getAccountProfile();

    /** Tells if the profile is this account's: its profile in one of its workspaces, or its account profile. */
    boolean ownsProfile(Profile profile);
}
