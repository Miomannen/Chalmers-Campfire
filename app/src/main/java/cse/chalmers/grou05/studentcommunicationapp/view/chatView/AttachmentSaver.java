package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;

/**
 * Saves a copy of a file from a message where the user chooses.
 * An interface, like LinkOpener, so the chat doesn't depend on file dialogs and can be tested without one.
 */
@FunctionalInterface
public interface AttachmentSaver {
    void save(Attachment attachment);
}
