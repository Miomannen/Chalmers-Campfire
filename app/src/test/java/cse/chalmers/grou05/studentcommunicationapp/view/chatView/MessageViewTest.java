package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MessageViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private static final Profile alice = new Profile("id", "Alice Andersson");
    private final Message message = new Message("Hello!", alice);

    @BeforeAll
    static void setUp(){
        alice.addTitle("TA");
        alice.addTitle("Student");
    }

    @Test
    public void theFirstMessageOfAGroupShowsWhoSentItAndWhen() {
        MessageView view = new MessageView(message, true);

        assertTrue(view.getStyleClass().contains("first-in-group"));
        assertEquals("AA", ((Label) view.lookup(".avatar")).getText());
        assertEquals("Alice Andersson", ((Label) view.lookup(".message-sender")).getText());
        assertNotNull(view.lookup(".message-time"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void everyTitleGetsABadge() {
        MessageView view = new MessageView(message, true);

        List<String> badges = view.lookupAll(".title-badge").stream()
                .map(node -> ((Label) node).getText())
                .toList();
        assertEquals(List.of("TA", "Student"), badges);
    }

    @Test
    public void aMessageThatContinuesAGroupOnlyShowsTheText() {
        MessageView view = new MessageView(message, false);

        assertFalse(view.getStyleClass().contains("first-in-group"));
        assertNull(view.lookup(".avatar"));
        assertNull(view.lookup(".message-sender"));
        assertNull(view.lookup(".title-badge"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void theTextIsShownWithItsMarkdown() {
        Message bold = new Message("Read **this**", alice);
        MessageView view = new MessageView(bold, true);

        Text boldText = (Text) view.lookup(".md-bold");
        assertEquals("this", boldText.getText());
        assertEquals("Read **this**", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void aMessageThatContinuesAGroupHasItsTimeForHovering() {
        MessageView view = new MessageView(message, false);

        assertEquals(MessageTime.timeOnly(message.getTime()), ((Label) view.lookup(".message-hover-time")).getText());
    }
}
