package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.function.Consumer;

// The only things ProfileSettingsController needs from the profile settings.
public interface ProfileSettingsDisplay {
    void showProfile(Profile profile);
    void showAccount(Account account);
    void showError(String message);
    // Tells the user that everything was saved.
    void showSaved();
    // Called with all values at once when the user presses Save.
    void setOnSave(Consumer<ProfileSettingsForm> handler);
}
