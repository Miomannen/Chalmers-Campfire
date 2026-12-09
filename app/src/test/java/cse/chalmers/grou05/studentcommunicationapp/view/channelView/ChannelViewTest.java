package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that handles its keys.
public class ChannelViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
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
