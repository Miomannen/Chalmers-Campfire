package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsForm;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;

public class ProfileSettingsController {
    private final Model model;
    private final ProfileSettingsDisplay view;
    // Shows the profile in the sidebar, so it has to be updated when the profile is saved.
    private final WorkspaceSummaryDisplay summary;

    /**
     * Controller for the profile settings window.<br>
     * Registers a save handler on the {@link ProfileSettingsDisplay} and passes the user's changes
     * on to the {@link Model}, which checks them and saves them all at once.
     */
    public ProfileSettingsController(Model model, ProfileSettingsDisplay view, WorkspaceSummaryDisplay summary) {
        this.model = model;
        this.view = view;
        this.summary = summary;

        view.setOnSave(this::save);
        view.setOnOpen(this::showSavedSettings);
    }

    /** Every time the settings open they show what is saved, and no message from an earlier save.
     * The profile is the one where you are now, e.g. in an open direct message's workspace.*/
    private void showSavedSettings() {
        view.clearStatus();
        view.showProfile(model.getCurrentProfile());
        view.showAccount(model.getActiveAccount());
    }

    /** If something is invalid the view isn't refreshed, so the user's edits stay in the fields and can be fixed.*/
    private void save(ProfileSettingsForm form) {
        try {
            model.saveProfileSettings(form.displayName(), form.email(), form.titles());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return;
        }
        // Read from the model after saving, so the view shows the values the way they were stored.
        view.showProfile(model.getCurrentProfile());
        view.showAccount(model.getActiveAccount());
        view.showSaved();
        summary.showWorkspace(model.getActiveWorkspace().getName(), model.getActiveProfile());
    }
}
