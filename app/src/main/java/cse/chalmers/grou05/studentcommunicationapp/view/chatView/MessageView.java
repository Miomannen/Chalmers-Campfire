package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * JavaFX component that shows a message with sender, time and text.
 * The first message in a group shows the sender's avatar, name, titles and time. The ones after it
 * (same sender, close in time) only show the text, so a conversation is easier to read.
 * Looks are in style.css (.message).
 * @author Alfred
 */
public class MessageView extends HBox {
    public MessageView(Message message, boolean startsGroup) {
        getStyleClass().add("message");
        if (startsGroup) {
            getStyleClass().add("first-in-group");
        }

        Label text = new Label(message.getText());
        text.getStyleClass().add("message-text");
        text.setWrapText(true);
        text.setMinHeight(Region.USE_PREF_SIZE);

        VBox body = new VBox();
        body.getStyleClass().add("message-body");
        body.setMinWidth(0);
        HBox.setHgrow(body, Priority.ALWAYS);

        // Keeps the text lined up under the name, also when the avatar isn't shown.
        StackPane avatarSlot = new StackPane();
        avatarSlot.getStyleClass().add("message-avatar-slot");

        if (startsGroup) {
            Avatar avatar = new Avatar();
            avatar.showName(message.getSender());
            avatarSlot.getChildren().add(avatar);
            body.getChildren().add(createHeader(message));
        } else {
            // The time of a message that continues a group, only shown on hover (see style.css).
            Label hoverTime = new Label(MessageTime.timeOnly(message.getTime()));
            hoverTime.getStyleClass().add("message-hover-time");
            avatarSlot.getChildren().add(hoverTime);
        }
        body.getChildren().add(text);
        getChildren().addAll(avatarSlot, body);
    }

    // Name, titles and time on one line, wrapping if there are many titles.
    private FlowPane createHeader(Message message) {
        Label sender = new Label(message.getSender());
        sender.getStyleClass().add("message-sender");

        FlowPane header = new FlowPane(sender);
        header.getStyleClass().add("message-header");
        for (String title : message.getSenderTitles()) {
            header.getChildren().add(createTitleBadge(title));
        }
        Label time = new Label(MessageTime.format(message.getTime(), LocalDate.now()));
        time.getStyleClass().add("message-time");
        header.getChildren().add(time);
        return header;
    }

    // A small rounded "pill" that shows one of the sender's titles next to the name.
    private Label createTitleBadge(String title) {
        Label badge = new Label(title);
        badge.getStyleClass().add("title-badge");
        return badge;
    }
}
