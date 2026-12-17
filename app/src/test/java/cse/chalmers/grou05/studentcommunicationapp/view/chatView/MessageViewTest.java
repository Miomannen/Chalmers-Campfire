package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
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
        MessageView view = new MessageView(message, true, address -> {}, attachment -> {}, profile -> {});

        assertTrue(view.getStyleClass().contains("first-in-group"));
        assertEquals("AA", ((Label) view.lookup(".avatar")).getText());
        assertEquals("Alice Andersson", ((Label) view.lookup(".message-sender")).getText());
        assertNotNull(view.lookup(".message-time"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void everyTitleGetsABadge() {
        MessageView view = new MessageView(message, true, address -> {}, attachment -> {}, profile -> {});

        List<String> badges = view.lookupAll(".title-badge").stream()
                .map(node -> ((Label) node).getText())
                .toList();
        assertEquals(List.of("TA", "Student"), badges);
    }

    @Test
    public void aMessageThatContinuesAGroupOnlyShowsTheText() {
        MessageView view = new MessageView(message, false, address -> {}, attachment -> {}, profile -> {});

        assertFalse(view.getStyleClass().contains("first-in-group"));
        assertNull(view.lookup(".avatar"));
        assertNull(view.lookup(".message-sender"));
        assertNull(view.lookup(".title-badge"));
        assertEquals("Hello!", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void theTextIsShownWithItsMarkdown() {
        Message bold = new Message("Read **this**", alice);
        MessageView view = new MessageView(bold, true, address -> {}, attachment -> {}, profile -> {});

        Text boldText = (Text) view.lookup(".md-bold");
        assertEquals("this", boldText.getText());
        assertEquals("Read **this**", ((MarkdownText) view.lookup(".message-text")).getSource());
    }

    @Test
    public void aMessageThatContinuesAGroupHasItsTimeForHovering() {
        MessageView view = new MessageView(message, false, address -> {}, attachment -> {}, profile -> {});

        assertEquals(MessageTime.timeOnly(message.getTime()), ((Label) view.lookup(".message-hover-time")).getText());
    }

    @Test
    public void clickingALinkOpensItsAddress() {
        List<String> opened = new ArrayList<>();
        Message withLink = new Message("Read [this](https://chalmers.se)", alice);
        MessageView view = new MessageView(withLink, true, opened::add, attachment -> {}, profile -> {});

        Text link = (Text) view.lookup(".md-link");
        assertEquals("this", link.getText());
        click(link, MouseButton.PRIMARY);

        assertEquals(List.of("https://chalmers.se"), opened);
    }

    @Test
    public void onlyTheLeftButtonOpensALink() {
        List<String> opened = new ArrayList<>();
        MessageView view = new MessageView(new Message("www.chalmers.se", alice), true, opened::add, attachment -> {}, profile -> {});

        click(view.lookup(".md-link"), MouseButton.SECONDARY);

        assertEquals(List.of(), opened);
    }

    @Test
    public void aDoubleClickOpensALinkOnce() {
        List<String> opened = new ArrayList<>();
        MessageView view = new MessageView(new Message("www.chalmers.se", alice), true, opened::add, attachment -> {}, profile -> {});
        Node link = view.lookup(".md-link");

        click(link, MouseButton.PRIMARY, 1);
        click(link, MouseButton.PRIMARY, 2);

        assertEquals(List.of("https://www.chalmers.se"), opened);
    }

    @Test
    public void hoveringOnePieceOfALinkMarksTheWholeLink() {
        Message withLink = new Message("[very **important**](https://a.se) text", alice);
        MessageView view = new MessageView(withLink, true, address -> {}, attachment -> {}, profile -> {});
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
        MessageView view = new MessageView(message, true, address -> fail("Nothing should be opened"), attachment -> {}, profile -> {});

        assertNull(view.lookup(".md-link"));
    }

    // --- files ---

    @Test
    public void aFileIsShownWithItsNameAndSize() {
        Message withFile = new Message("Here", alice, List.of(new Attachment("report.pdf", new byte[2048])));
        MessageView view = new MessageView(withFile, true, address -> {}, attachment -> {}, profile -> {});

        assertEquals("report.pdf", ((Label) view.lookup(".attachment-card .attachment-name")).getText());
        assertEquals("2 KB", ((Label) view.lookup(".attachment-card .attachment-size")).getText());
        assertNull(view.lookup(".attachment-preview"));
    }

    @Test
    public void saveGivesTheFileToTheSaver() {
        Attachment file = new Attachment("report.pdf", new byte[]{1, 2});
        List<Attachment> saved = new ArrayList<>();
        MessageView view = new MessageView(new Message("", alice, List.of(file)), true, address -> {}, saved::add, profile -> {});

        ((Button) view.lookup(".attachment-save")).fire();

        assertEquals(List.of(file), saved);
    }

    @Test
    public void aMessageWithOnlyAFileHasNoText() {
        MessageView view = new MessageView(new Message("", alice, List.of(new Attachment("a.txt", new byte[1]))),
                true, address -> {}, attachment -> {}, profile -> {});

        assertNull(view.lookup(".message-text"));
        assertNotNull(view.lookup(".attachment-card"));
    }

    @Test
    public void everyFileInAMessageIsShown() {
        Message withFiles = new Message("", alice, List.of(
                new Attachment("a.pdf", new byte[1]), new Attachment("b.zip", new byte[2])));

        MessageView view = new MessageView(withFiles, true, address -> {}, attachment -> {}, profile -> {});

        List<String> names = view.lookupAll(".attachment-card .attachment-name").stream()
                .map(node -> ((Label) node).getText())
                .toList();
        assertEquals(List.of("a.pdf", "b.zip"), names);
    }

    // Images are saved from a right-click menu later, so they don't get the card.
    @Test
    public void anImageIsOnlyAPreview() throws IOException {
        BufferedImage image = new BufferedImage(4, 3, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        Message withImage = new Message("", alice, List.of(new Attachment("photo.png", png.toByteArray())));

        MessageView view = new MessageView(withImage, true, address -> {}, attachment -> {}, profile -> {});

        assertNotNull(view.lookup(".attachment-preview"));
        assertNull(view.lookup(".attachment-card"));
    }

    // A clip the size of the shown image, so only the corners are hidden and the image isn't changed.
    @Test
    public void anImageHasRoundedCorners() throws IOException {
        BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        MessageView view = new MessageView(new Message("", alice, List.of(new Attachment("photo.png", png.toByteArray()))),
                true, address -> {}, attachment -> {}, profile -> {});

        ImageView preview = (ImageView) view.lookup(".attachment-preview");
        Rectangle clip = (Rectangle) preview.getClip();

        assertTrue(clip.getArcWidth() > 0);
        assertEquals(preview.getLayoutBounds().getWidth(), clip.getWidth());
        assertEquals(preview.getLayoutBounds().getHeight(), clip.getHeight());
        assertEquals(400, preview.getImage().getWidth());
    }

    // A file named like an image that isn't one only gets the card, instead of an empty preview.
    @Test
    public void aBrokenImageOnlyGetsTheCard() {
        Message broken = new Message("", alice, List.of(new Attachment("photo.png", new byte[]{1, 2, 3})));

        MessageView view = new MessageView(broken, true, address -> {}, attachment -> {}, profile -> {});

        assertNull(view.lookup(".attachment-preview"));
        assertNotNull(view.lookup(".attachment-card"));
    }

    @Test
    public void clickingTheAvatarOrNameOpensTheSendersProfile() {
        List<Profile> opened = new ArrayList<>();
        MessageView view = new MessageView(message, true, address -> {}, attachment -> {}, opened::add);

        click(view.lookup(".avatar"), MouseButton.PRIMARY);
        click(view.lookup(".message-sender"), MouseButton.PRIMARY);

        assertEquals(List.of(alice, alice), opened);
    }

    @Test
    public void rightClickingTheNameDoesNotOpenTheProfile() {
        MessageView view = new MessageView(message, true, address -> {}, attachment -> {},
                profile -> fail("Nothing should be opened"));

        click(view.lookup(".message-sender"), MouseButton.SECONDARY);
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
