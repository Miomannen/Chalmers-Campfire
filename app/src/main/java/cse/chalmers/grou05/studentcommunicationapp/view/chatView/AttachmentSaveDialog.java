package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** Saves a copy of a file from a message:<br> Asks where with the computer's save dialog, with the
 * file's own name filled in, and writes the copy there. Shows an error if it can't be written.*/
public class AttachmentSaveDialog implements AttachmentSaver {
    // The dialogs are shown on top of this node's window.
    private final Node owner;

    public AttachmentSaveDialog(Node owner) {
        this.owner = owner;
    }

    @Override
    public void save(Attachment attachment) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save file");
        chooser.setInitialFileName(attachment.getFileName());
        File file = chooser.showSaveDialog(window());
        if (file == null) {
            return;
        }
        try {
            Files.write(file.toPath(), attachment.getContent());
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR, "Could not save " + attachment.getFileName() + ".");
            error.setHeaderText(null);
            error.initOwner(window());
            error.show();
        }
    }

    /** null until the node is in a window, then the dialogs are just not tied to one.*/
    private Window window() {
        return owner.getScene() == null ? null : owner.getScene().getWindow();
    }
}
