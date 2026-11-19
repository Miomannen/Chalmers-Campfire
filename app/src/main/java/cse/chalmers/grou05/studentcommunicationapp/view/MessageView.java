package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.format.DateTimeFormatter;
import app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Message;
//Wr

/**
 * JavaFX component that shows a message with sender, time and text.
 * @author Alfred
 */
public class MessageView extends VBox {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public MessageView (Message message) {
        Label sender = new Label(message.getSender());
        sender.setStyle("-fx-font-weight: bold;");

        Label time = new Label(message.getTime().format(TIME_FORMAT));
        sender.setStyle("-fx-text-fill: gray; -fx-font-size: 10;");

        Label text = new Label(message.getText());
        text.setWrapText(true);

        setSpacing(2);
        getChildren().addAll(new HBox(8, sender, time), text);
    }

}
