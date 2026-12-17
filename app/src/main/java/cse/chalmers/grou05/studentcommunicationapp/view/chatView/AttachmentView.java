package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.ByteArrayInputStream;
import java.util.Locale;

/** The file in a message. An image is only shown as a small preview, without a card: it will be
 * saved from a right-click menu later. Other files get a card with an icon, the name, the size and Save.*/
class AttachmentView extends VBox {
    private static final double PREVIEW_WIDTH = 280;
    private static final double PREVIEW_HEIGHT = 200;
    // The same as the file cards' corners in style.css.
    private static final double CORNER_RADIUS = 10;

    AttachmentView(Attachment attachment, AttachmentSaver saver) {
        getStyleClass().add("attachment");
        ImageView preview = attachment.isImage() ? preview(attachment) : null;
        // A file that only looks like an image by its name gets the card, so it can still be saved.
        getChildren().add(preview != null ? preview : card(attachment, saver));
        setMaxWidth(Region.USE_PREF_SIZE);
    }

    private static ImageView preview(Attachment attachment) {
        Image image = new Image(new ByteArrayInputStream(attachment.getContent()));
        if (image.isError()) {
            return null;
        }
        ImageView view = new ImageView(image);
        view.getStyleClass().add("attachment-preview");
        view.setPreserveRatio(true);
        view.setFitWidth(Math.min(PREVIEW_WIDTH, image.getWidth()));
        view.setFitHeight(Math.min(PREVIEW_HEIGHT, image.getHeight()));
        view.setSmooth(true);
        roundCorners(view, CORNER_RADIUS);
        return view;
    }


    private static HBox card(Attachment attachment, AttachmentSaver saver) {
        Region icon = new Region();
        icon.getStyleClass().add("file-icon");

        Label name = new Label(attachment.getFileName());
        name.getStyleClass().add("attachment-name");
        Label size = new Label(formatSize(attachment.getSize()));
        size.getStyleClass().add("attachment-size");
        VBox text = new VBox(name, size);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button save = new Button("Save");
        save.getStyleClass().add("attachment-save");
        save.setTooltip(new Tooltip("Save a copy on your computer"));
        save.setMinWidth(Region.USE_PREF_SIZE);
        save.setOnAction(e -> saver.save(attachment));

        HBox card = new HBox(icon, text, save);
        card.getStyleClass().add("attachment-card");
        return card;
    }

    /** A file's size the way people read it, e.g. "820 B", "14 KB" or "2.4 MB".
     * One decimal for MB, always with a point so it looks the same on every computer.*/
    static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return Math.round(bytes / 1024.0) + " KB";
        }
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024));
    }

    /** Rounded corners for an image. An ImageView can't get them from CSS, so it's a clip the size
     * the image is shown in. It only hides the corners: the image itself is not scaled or changed.*/
    static void roundCorners(ImageView view, double radius) {
        Rectangle clip = new Rectangle();
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        clip.widthProperty().bind(view.layoutBoundsProperty().map(bounds -> bounds.getWidth()));
        clip.heightProperty().bind(view.layoutBoundsProperty().map(bounds -> bounds.getHeight()));
        view.setClip(clip);
    }
}
