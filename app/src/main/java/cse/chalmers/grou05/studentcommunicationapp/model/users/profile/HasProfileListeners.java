package cse.chalmers.grou05.studentcommunicationapp.model.users.profile;

/** Only {@link addListener} and {@link removeListener} are part of the interface.
 * Notifying listeners stays private in the implementing class*/
public interface HasProfileListeners {
    void addListener(ProfileListener listener);
    void removeListener(ProfileListener listener);
}
