package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The view is placed in a scene but never shown. The scene gives the list its skin,
// which is where its own keyboard handling lives.
public class ChannelViewTest {
    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Another test class has already started it, that's fine.
        }
    }

    private final Channel first = new Channel("1", "general", true);
    private final Channel second = new Channel("2", "random", true);
    private final ChannelView view = new ChannelView(List.of(first, second));
    private Channel chosen;

    public ChannelViewTest() {
        new Scene(view);
        view.applyCss();
        view.addListener(channel -> chosen = channel);
    }

    @Test
    public void nextChannelIsTheOneBelowAndStartsOverAtTheEnd() {
        view.selectRelative(1);
        assertSame(second, chosen);

        view.selectRelative(1);
        assertSame(first, chosen);
    }

    @Test
    public void previousChannelFromTheFirstIsTheLast() {
        view.selectRelative(-1);

        assertSame(second, chosen);
    }

    @Test
    public void arrowKeysDoNotChangeChannel() {
        ListView<?> list = (ListView<?>) view.lookup(".list-view");
        for (KeyCode key : List.of(KeyCode.DOWN, KeyCode.PAGE_DOWN, KeyCode.END)) {
            list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
        }

        assertSame(first, chosen);
    }
}
