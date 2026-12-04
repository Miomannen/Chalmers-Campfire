package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsForm;

public class ProfileSettingsController {
    private final Model model;
    private final ProfileSettingsDisplay view;

    /**
     * Controller for the profile settings window.
     * Registers a save handler on the {@link ProfileSettingsDisplay} and passes the user's changes
     * on to the {@link Model}, which checks them and saves them all at once.
     * @author Alfred
     */
    public ProfileSettingsController(Model model, ProfileSettingsDisplay view) {
        this.model = model;
        this.view = view;

        view.setOnSave(this::save);
    }

    // If something is invalid the view isn't refreshed, so the user's edits stay in the fields and can be fixed.
    private void save(ProfileSettingsForm form) {
        try {
            model.saveProfileSettings(form.displayName(), form.email(), form.titles());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return;
        }
        // Read from the model after saving, so the view shows the values the way they were stored.
        view.showProfile(model.getActiveProfile());
        view.showAccount(model.getActiveAccount());
        view.showSaved();
    }
}
