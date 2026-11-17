package cse.chalmers.grou05.studentcommunicationapp.view;

import app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Message;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ChatLogWindowBuilder {

    public StackPane createChatLogWindow() {
        VBox messageBox = new VBox(15);
        messageBox.setPadding(new Insets(5));

        for (Message message : createTestMessages()) {
            messageBox.getChildren().add(new MessageView(message));
        }

        ScrollPane scrollPane = new ScrollPane(messageBox);
        scrollPane.setFitToWidth(true);

        StackPane chatLogWindow = new StackPane(scrollPane);
        chatLogWindow.setPrefSize(200, 200);
        return chatLogWindow;
    }
    // Bara för att testa, ska tas bort. Antar att den ska ersättas med meddelanden från chatlog?
    private List<Message> createTestMessages() {
        return List.of(
                new Message("hejsvejs", "Alfred"),
                new Message("det här är ett lite längre meddelande för att testa radbrytning i fönstret efrnwoeirfunsdiufnsdikjgfvnidfkjvnsdiufkvnfsikuvn", "Alfred"),
                new Message("tredje meddellandet", "Alfred"),
                new Message("mer meddelanden för att testa scroll", "Alfred"),
                new Message("mer meddelanden för att testa scroll", "Alfred"),
                new Message("mer meddelanden för att testa scroll", "Alfred"));
    }
}