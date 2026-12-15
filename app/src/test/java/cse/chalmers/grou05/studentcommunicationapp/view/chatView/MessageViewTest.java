package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
        MessageView view = new MessageView(message, true, address -> {});

        assertTrue(view.getStyleClass().contains("first-in-group"));
        assertEquals("AA", ((Label) view.lookup(".avatar")).getText());
        assertEquals("Alice Andersson", ((Label) view.lookup(".message-sender")).getText());
        assertNotNull(view.lookup(".message-time"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void everyTitleGetsABadge() {
        MessageView view = new MessageView(message, true, address -> {});

        List<String> badges = view.lookupAll(".title-badge").stream()
                .map(node -> ((Label) node).getText())
                .toList();
        assertEquals(List.of("TA", "Student"), badges);
    }

    @Test
    public void aMessageThatContinuesAGroupOnlyShowsTheText() {
        MessageView view = new MessageView(message, false, address -> {});

        assertFalse(view.getStyleClass().contains("first-in-group"));
        assertNull(view.lookup(".avatar"));
        assertNull(view.lookup(".message-sender"));
        assertNull(view.lookup(".title-badge"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void theTextIsShownWithItsMarkdown() {
        Message bold = new Message("Read **this**", alice);
        MessageView view = new MessageView(bold, true, address -> {});

        Text boldText = (Text) view.lookup(".md-bold");
        assertEquals("this", boldText.getText());
        assertEquals("Read **this**", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void aMessageThatContinuesAGroupHasItsTimeForHovering() {
        MessageView view = new MessageView(message, false, address -> {});

        assertEquals(MessageTime.timeOnly(message.getTime()), ((Label) view.lookup(".message-hover-time")).getText());
    }

    @Test
    public void clickingALinkOpensItsAddress() {
        List<String> opened = new ArrayList<>();
        Message withLink = new Message("Read [this](https://chalmers.se)", alice);
        MessageView view = new MessageView(withLink, true, opened::add);

        Text link = (Text) view.lookup(".md-link");
        assertEquals("this", link.getText());
        click(link, MouseButton.PRIMARY);

        assertEquals(List.of("https://chalmers.se"), opened);
    }

    @Test
    public void onlyTheLeftButtonOpensALink() {
        List<String> opened = new ArrayList<>();
        MessageView view = new MessageView(new Message("www.chalmers.se", alice), true, opened::add);

        click(view.lookup(".md-link"), MouseButton.SECONDARY);

        assertEquals(List.of(), opened);
    }

    @Test
    public void aDoubleClickOpensALinkOnce() {
        List<String> opened = new ArrayList<>();
        MessageView view = new MessageView(new Message("www.chalmers.se", alice), true, opened::add);
        Node link = view.lookup(".md-link");

        click(link, MouseButton.PRIMARY, 1);
        click(link, MouseButton.PRIMARY, 2);

        assertEquals(List.of("https://www.chalmers.se"), opened);
    }

    @Test
    public void hoveringOnePieceOfALinkMarksTheWholeLink() {
        Message withLink = new Message("[very **important**](https://a.se) text", alice);
        MessageView view = new MessageView(withLink, true, address -> {});
        List<Node> pieces = List.copyOf(view.lookupAll(".md-link"));
        assertEquals(2, pieces.size());

        Event.fireEvent(pieces.get(0), mouse(MouseEvent.MOUSE_ENTERED, MouseButton.NONE, 0));
        assertTrue(pieces.stream().allMatch(MessageViewTest::isLinkHovered));

        Event.fireEvent(pieces.get(0), mouse(MouseEvent.MOUSE_EXITED, MouseButton.NONE, 0));
        assertTrue(pieces.stream().noneMatch(MessageViewTest::isLinkHovered));
    }

    private static boolean isLinkHovered(Node node) {
        return node.getPseudoClassStates().contains(PseudoClass.getPseudoClass("link-hover"));
    }

    @Test
    public void textThatIsNotALinkCantBeClicked() {
        MessageView view = new MessageView(message, true, address -> fail("Nothing should be opened"));

        assertNull(view.lookup(".md-link"));
    }

    private static void click(Node node, MouseButton button) {
        click(node, button, 1);
    }

    private static void click(Node node, MouseButton button, int clickCount) {
        Event.fireEvent(node, mouse(MouseEvent.MOUSE_CLICKED, button, clickCount));
    }

    private static MouseEvent mouse(EventType<MouseEvent> type, MouseButton button, int clickCount) {
        return new MouseEvent(type, 0, 0, 0, 0, button, clickCount,
                false, false, false, false, button == MouseButton.PRIMARY, false,
                button == MouseButton.SECONDARY, true, false, true, null);
    }
}
