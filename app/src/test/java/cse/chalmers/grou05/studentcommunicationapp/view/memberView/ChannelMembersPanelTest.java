package cse.chalmers.grou05.studentcommunicationapp.view.memberView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that makes its cells.
public class ChannelMembersPanelTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final ChannelMembersPanel panel = new ChannelMembersPanel();

    public ChannelMembersPanelTest() {
        new Scene(panel);
    }

    private ListView<?> list() {
        return (ListView<?>) panel.lookup(".members-list");
    }

    private String heading() {
        return ((Label) panel.lookup(".members-heading")).getText();
    }

    @Test
    public void startsHidden() {
        assertFalse(panel.isOpen());
        assertFalse(panel.isManaged());
    }

    @Test
    public void toggleShowsAndHides() {
        panel.toggle();
        assertTrue(panel.isOpen());

        panel.toggle();
        assertFalse(panel.isOpen());
    }

    @Test
    public void membersAreShownInTheGivenOrderWithTheirCount() {
        List<ChannelMemberRow> members = List.of(
                new ChannelMemberRow("p1", "Bertil", List.of(), true),
                new ChannelMemberRow("p2", "Anna", List.of("TA"), false));

        panel.showMembers(members);

        assertEquals(members, list().getItems());
        assertEquals("MEMBERS — 2", heading());
    }

    @Test
    public void noMembersSaysSo() {
        panel.showMembers(List.of());

        assertTrue(list().getItems().isEmpty());
        assertEquals("No members", ((Label) list().getPlaceholder()).getText());
    }

    // The badge is only shown for admins.
    @Test
    public void onlyAdminsHaveAnAdminBadge() {
        panel.toggle();
        panel.resize(260, 400);
        panel.showMembers(List.of(
                new ChannelMemberRow("p1", "Bertil", List.of(), true),
                new ChannelMemberRow("p2", "Anna", List.of(), false)));
        panel.applyCss();
        panel.layout();

        long shownBadges = panel.lookupAll(".member-admin-badge").stream()
                .filter(node -> node.isVisible() && node.getParent() != null)
                .count();
        assertEquals(1, shownBadges);
    }

    @Test
    public void clickingAMemberReportsTheirId() {
        List<String> opened = new ArrayList<>();
        panel.setOnOpenMember(opened::add);
        panel.toggle();
        panel.resize(260, 400);
        panel.showMembers(List.of(new ChannelMemberRow("p2", "Anna", List.of(), false)));
        panel.applyCss();
        panel.layout();

        ListCell<?> cell = panel.lookupAll(".member-cell").stream()
                .map(node -> (ListCell<?>) node)
                .filter(c -> !c.isEmpty())
                .findFirst().orElseThrow();
        cell.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, false, false, true, null));

        assertEquals(List.of("p2"), opened);
    }

    // The count is shown on the members button, also while the panel is hidden.
    @Test
    public void theCountFollowsTheShownMembers() {
        panel.showMembers(List.of(
                new ChannelMemberRow("p1", "Bertil", List.of(), true),
                new ChannelMemberRow("p2", "Anna", List.of(), false)));
        assertEquals(2, panel.memberCountProperty().get());

        panel.showMembers(List.of());
        assertEquals(0, panel.memberCountProperty().get());
    }

    @Test
    public void thePanelCanBeShownAndHidden() {
        panel.setShown(true);
        assertTrue(panel.isOpen());

        panel.setShown(false);
        assertFalse(panel.isOpen());
        assertFalse(panel.isManaged());
    }
}
