package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsView;

public class ProfileSettingsController {
    private final Account account;
    private final Profile profile;
    private final ProfileSettingsView view;

    /**
     * Controller for the profile settings window.
     * Registers handlers on the {@link ProfileSettingsView} and applies the user's
     * changes to the {@link Account} and {@link profile}.
     * @author Alfred
     */
    public ProfileSettingsController(Account account, Profile profile, ProfileSettingsView view) {
        this.account = account;
        this.profile = profile;
        this.view = view;

        view.setOnSaveDisplayName(this::saveDisplayName);
        view.setOnSaveEmail(this::saveEmail);
        view.setOnAddTitle(this::addTitle);
        view.setOnRemoveTitle(this::removeTitle);
    }

    private void saveDisplayName(String displayName) {
        profile.setName(displayName);
        view.showProfile(profile);
    }

    private void saveEmail(String email) {
        try {account.setEmail(email);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showAccount(account);
    }

    private void addTitle(String title) {
        try {profile.addTitle(title);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showProfile(profile);
    }

    private void removeTitle(String title) {
        try {profile.removeTitle(title);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
        view.showProfile(profile);
    }
}
