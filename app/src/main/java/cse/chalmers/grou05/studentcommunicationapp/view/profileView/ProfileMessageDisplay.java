package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.function.Consumer;

/** The only thing DirectMessageController needs from the profile panel: its "Message" button. */
public interface ProfileMessageDisplay {
    /** Called with the shown profile when "Message" is clicked, to open a direct message with them. */
    void setOnMessage(Consumer<Profile> handler);
}
