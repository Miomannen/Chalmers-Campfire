package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.format.DateTimeFormatter;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
//Wr

/**
 * JavaFX component that shows a message with sender, time and text.
 * @author Alfred
 */
public class MessageView extends VBox {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public MessageView (Message message) {
        Label sender = new Label(message.getSender().getName());
        sender.setStyle("-fx-font-weight: bold;");

        Label time = new Label(message.getTime().format(TIME_FORMAT));
        time.setStyle("-fx-text-fill: gray; -fx-font-size: 10;");

        Label text = new Label(message.getText());
        text.setWrapText(true);

        HBox header = new HBox(8, sender);
        header.setAlignment(Pos.CENTER_LEFT);
        for (String title : message.getSender().getTitles()) {
            header.getChildren().add(createTitleBadge(title));
        }
        header.getChildren().add(time);

        setSpacing(2);
        getChildren().addAll(header, text);
    }

    // A small rounded "pill" that shows one of the sender's titles next to the name.
    private Label createTitleBadge(String title) {
        Label badge = new Label(title);
        badge.setStyle(
                "-fx-background-color: #5865f2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 9;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 1 6 1 6;" +
                "-fx-background-radius: 8;"
        );
        return badge;
    }

}
