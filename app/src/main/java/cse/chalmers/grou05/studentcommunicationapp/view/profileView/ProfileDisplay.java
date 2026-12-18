package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

/** The only things ProfileViewController needs from the profile panel. */
public interface ProfileDisplay {
    /**
     * Opens the panel with the profile, or switches to it if another profile is shown.
     *
     * @param isOwnProfile true if it is the logged-in person's own profile, which can be edited
     * @param canMessage true if a direct message can be started with them, which shows a "Message" button
     */
    void showProfile(Profile profile, boolean isOwnProfile, boolean canMessage);

    /** Opens the panel with the profile, without a "Message" button. */
    default void showProfile(Profile profile, boolean isOwnProfile) {
        showProfile(profile, isOwnProfile, false);
    }

    /** Closes the panel. Does nothing if it's already closed. */
    void closeProfile();
}
