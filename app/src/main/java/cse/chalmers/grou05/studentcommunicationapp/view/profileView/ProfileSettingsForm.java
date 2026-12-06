package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import java.util.List;
import java.util.Objects;

/**
 * Everything the user has filled in in the profile settings, sent to the controller in one go
 * when Save is pressed. Only holds the values, it doesn't check if they are valid.
 */
public record ProfileSettingsForm(String displayName, String email, List<String> titles) {
    // List.copyOf so that the form can't be changed afterwards through the list that was passed in.
    public ProfileSettingsForm {
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(email, "email");
        titles = List.copyOf(titles);
    }
}
