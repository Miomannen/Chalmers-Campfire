package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * JavaFX component that shows a message with sender, time and text. The text can use markdown.
 * Only the first message of a group shows the sender, the ones after it only the text.
 * Clicking the sender's avatar or name opens their profile.
 * @author Alfred
 */
public class MessageView extends HBox {
    // saver saves a copy of one of the message's files, and onOpenProfile opens the sender's profile.
    public MessageView(Message message, boolean startsGroup, LinkOpener linkOpener, AttachmentSaver saver,
                       Consumer<Profile> onOpenProfile) {
        getStyleClass().add("message");
        if (startsGroup) {
            getStyleClass().add("first-in-group");
        }

        VBox body = new VBox();
        body.getStyleClass().add("message-body");
        body.setMinWidth(0);
        HBox.setHgrow(body, Priority.ALWAYS);

        // Keeps the text lined up under the name, also when the avatar isn't shown.
        StackPane avatarSlot = new StackPane();
        avatarSlot.getStyleClass().add("message-avatar-slot");

        if (startsGroup) {
            Avatar avatar = new Avatar();
            avatar.showName(message.getSender().getName());
            opensProfile(avatar, message.getSender(), onOpenProfile);
            avatarSlot.getChildren().add(avatar);
            body.getChildren().add(createHeader(message, onOpenProfile));
        } else {
            // Only shown on hover, see style.css.
            Label hoverTime = new Label(MessageTime.timeOnly(message.getTime()));
            hoverTime.getStyleClass().add("message-hover-time");
            avatarSlot.getChildren().add(hoverTime);
        }
        // A message with only a file has no text to show.
        if (!message.getText().isBlank()) {
            body.getChildren().add(new MarkdownText(message.getText(), linkOpener));
        }
        if (!message.getAttachments().isEmpty()) {
            body.getChildren().add(createAttachments(message, saver));
        }
        getChildren().addAll(avatarSlot, body);
    }

    // The files side by side, wrapping to the next row when they don't fit.
    private FlowPane createAttachments(Message message, AttachmentSaver saver) {
        FlowPane attachments = new FlowPane();
        attachments.getStyleClass().add("message-attachments");
        for (Attachment attachment : message.getAttachments()) {
            attachments.getChildren().add(new AttachmentView(attachment, saver));
        }
        return attachments;
    }

    // Name, titles and time on one line, wrapping if there are many titles.
    private FlowPane createHeader(Message message, Consumer<Profile> onOpenProfile) {
        Label sender = new Label(message.getSender().getName());
        sender.getStyleClass().add("message-sender");
        opensProfile(sender, message.getSender(), onOpenProfile);

        FlowPane header = new FlowPane(sender);
        header.getStyleClass().add("message-header");
        for (String title : message.getSender().getTitles()) {
            header.getChildren().add(createTitleBadge(title));
        }
        Label time = new Label(MessageTime.format(message.getTime(), LocalDate.now()));
        time.getStyleClass().add("message-time");
        header.getChildren().add(time);
        return header;
    }

    // Like in Discord, both the avatar and the name open the profile, with a left click.
    private static void opensProfile(Node node, Profile sender, Consumer<Profile> onOpenProfile) {
        node.setCursor(Cursor.HAND);
        node.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                onOpenProfile.accept(sender);
                event.consume();
            }
        });
    }

    // A small rounded "pill" that shows one of the sender's titles next to the name.
    private Label createTitleBadge(String title) {
        Label badge = new Label(title);
        badge.getStyleClass().add("title-badge");
        return badge;
    }
}
