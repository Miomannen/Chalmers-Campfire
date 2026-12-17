package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

/** What the controllers need from the sidebar: which workspace is open and who you are in it.
 * Both are shown together, since every workspace has its own profile.*/
public interface WorkspaceSummaryDisplay {
    void showWorkspace(String workspaceName, Profile profile);
}
