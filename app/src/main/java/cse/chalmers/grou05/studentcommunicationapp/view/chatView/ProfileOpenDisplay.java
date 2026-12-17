package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.function.Consumer;

/**
 * The only thing ProfileViewController needs from the chat: to be told when someone's
 * avatar or name is clicked.
 */
public interface ProfileOpenDisplay {
    /** Called with the profile whose avatar or name was clicked. */
    void setOnOpenProfile(Consumer<Profile> handler);
}
