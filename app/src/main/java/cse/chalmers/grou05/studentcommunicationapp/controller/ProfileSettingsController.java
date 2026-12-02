package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;

public class ProfileSettingsController {
    // The profile is read from the model on each change, so it always belongs to the active workspace.
    private final Model model;
    private final ProfileSettingsDisplay view;

    /**
     * Controller for the profile settings window.
     * Registers handlers on the {@link ProfileSettingsDisplay} and applies the user's
     * changes to the active account and profile in the {@link Model}.
     * @author Alfred
     */
    public ProfileSettingsController(Model model, ProfileSettingsDisplay view) {
        this.model = model;
        this.view = view;

        view.setOnSaveDisplayName(this::saveDisplayName);
        view.setOnSaveEmail(this::saveEmail);
        view.setOnAddTitle(this::addTitle);
        view.setOnRemoveTitle(this::removeTitle);
    }

    private void saveDisplayName(String displayName) {
        model.getActiveProfile().setName(displayName);
        view.showProfile(model.getActiveProfile());
    }

    private void saveEmail(String email) {
        try {model.getActiveAccount().setEmail(email);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showAccount(model.getActiveAccount());
    }

    private void addTitle(String title) {
        try {model.getActiveProfile().addTitle(title);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showProfile(model.getActiveProfile());
    }

    private void removeTitle(String title) {
        try {model.getActiveProfile().removeTitle(title);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showProfile(model.getActiveProfile());
    }
}
