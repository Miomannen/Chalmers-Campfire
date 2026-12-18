package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ProfileOpenDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;

/**
 * Controller for the profile panel.
 * Opens the profile whose avatar or name was clicked in the chat in the {@link ProfileDisplay},
 * and asks the {@link Model} if it is the logged-in person's own profile.
 * Closes the panel when the workspace changes, since the profile belongs to the old workspace.
 */
public class ProfileViewController implements WorkspaceViewListener {
    private final Model model;
    private final ProfileDisplay display;

    public ProfileViewController(Model model, ProfileOpenDisplay chat, ProfileDisplay display) {
        this.model = model;
        this.display = display;
        chat.setOnOpenProfile(this::open);
    }

    /**
     * Opens the profile in the profile panel. Also used by the member list and the user search,
     * so every place that opens a profile shows it the same way.
     */
    public void open(Profile profile) {
        // "Message" is only shown for someone else in the active workspace, the model decides who that is.
        display.showProfile(profile, profile == model.getCurrentProfile(), model.canMessage(profile));
    }

    @Override
    public void updateWorkspaceChoice(Workspace workspace) {
        display.closeProfile();
    }
}
