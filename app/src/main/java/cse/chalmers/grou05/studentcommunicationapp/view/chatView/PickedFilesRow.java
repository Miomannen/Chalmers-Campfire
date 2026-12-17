package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput.PickedFile;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.function.IntConsumer;

/** The files picked to be sent, in a row above the text (see {@link TextWritingWindow}). Images are small
 * squares, like in Messenger, other files show their name and size. Each has an × to remove it.*/
class PickedFilesRow extends FlowPane {
    private static final double THUMBNAIL_SIZE = 64;
    private static final double CORNER_RADIUS = 10;

    /** Called with the index of the file whose × was pressed.*/
    private final IntConsumer onRemove;

    PickedFilesRow(IntConsumer onRemove) {
        this.onRemove = onRemove;
        getStyleClass().add("picked-files");
    }

    /** Built again every time, so each × knows the index of its file in the new list.
     * Hidden, and takes no space, when there are no files.*/
    void show(List<PickedFile> files) {
        getChildren().clear();
        for (int i = 0; i < files.size(); i++) {
            PickedFile file = files.get(i);
            getChildren().add(file.isImage() ? thumbnail(file, i) : chip(file, i));
        }
        setVisible(!files.isEmpty());
        setManaged(!files.isEmpty());
    }

    /** The file's name and size with an × to remove it, like an attachment in an email.*/
    private HBox chip(PickedFile file, int index) {
        Region icon = new Region();
        icon.getStyleClass().add("file-icon");
        Label name = new Label(file.fileName());
        name.getStyleClass().add("attachment-name");
        Label size = new Label(AttachmentView.formatSize(file.sizeInBytes()));
        size.getStyleClass().add("attachment-size");
        HBox chip = new HBox(icon, name, size, removeButton("attachment-remove", "Remove the file", index));
        chip.getStyleClass().add("attachment-chip");
        // Only as big as its content, also next to the taller image previews.
        chip.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return chip;
    }

    /** An image cropped to a square from its middle, with an × in the corner to remove it.
     * A file that can't be shown as an image gets the chip, so it can still be seen and removed.*/
    private Node thumbnail(PickedFile file, int index) {
        Image picture = new Image(new ByteArrayInputStream(file.image()));
        if (picture.isError()) {
            return chip(file, index);
        }
        ImageView thumbnail = new ImageView(picture);
        thumbnail.getStyleClass().add("attachment-thumbnail");
        thumbnail.setViewport(squareFromMiddle(picture));
        thumbnail.setFitWidth(THUMBNAIL_SIZE);
        thumbnail.setFitHeight(THUMBNAIL_SIZE);
        thumbnail.setSmooth(true);
        AttachmentView.roundCorners(thumbnail, CORNER_RADIUS);
        Tooltip.install(thumbnail, new Tooltip(file.fileName()));

        Button remove = removeButton("thumbnail-remove", "Remove the image", index);
        StackPane.setAlignment(remove, Pos.TOP_RIGHT);
        StackPane preview = new StackPane(thumbnail, remove);
        preview.getStyleClass().add("attachment-image-preview");
        return preview;
    }

    private Button removeButton(String styleClass, String tooltip, int index) {
        Button remove = new Button("×");
        remove.getStyleClass().add(styleClass);
        remove.setTooltip(new Tooltip(tooltip));
        remove.setFocusTraversable(false);
        remove.setOnAction(e -> onRemove.accept(index));
        return remove;
    }

    /** The largest square in the middle of the image, so it isn't stretched to fit the square.*/
    private static Rectangle2D squareFromMiddle(Image image) {
        double side = Math.min(image.getWidth(), image.getHeight());
        return new Rectangle2D((image.getWidth() - side) / 2, (image.getHeight() - side) / 2, side, side);
    }
}
