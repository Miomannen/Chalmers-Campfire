package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** The only things {@link cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController} needs
 * from the box to write messages in.*/
public interface MessageInput {
    /** A file picked to be sent, as it is shown above the message box. image is the file's content
     * if it's an image, so a small preview can be shown, otherwise null.*/
    record PickedFile(String fileName, long sizeInBytes, byte[] image) {
        public boolean isImage() {
            return image != null;
        }
    }

    /** Called with the trimmed text when the user presses Send or Enter, also when it's empty,
     * since files can be sent without text. The controller decides if there is anything to send.*/
    void setOnSend(Consumer<String> handler);
    /** Called with the files the user picked or dropped, one or more at a time.*/
    void setOnAttach(Consumer<List<Path>> handler);
    /** Called with the index (in the list last shown) of a file the user removes before sending.*/
    void setOnRemoveAttachment(IntConsumer handler);

    /** Shows the picked files above the text, each with a way to remove it. Empty shows nothing.*/
    void showAttachments(List<PickedFile> files);
    /** E.g. that a file is too large. Hidden again when something is sent or more files are picked.*/
    void showError(String message);
    /** The message was sent: empties the text and hides the files and any error.*/
    void messageSent();
}
