package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLogListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.layout.StackPane;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * The messages of the open channel. A ListView, so only the visible messages have views.
 * New messages scroll into view if the reader is at the bottom. If they are reading further up,
 * the list stays where it is (a ListView keeps its place when rows are added at the end) and a
 * "New messages" button shows up instead.
 */
public class ChatLogWindow extends StackPane implements ChatLogListener {
    // Messages from the same sender closer than this are shown as one group.
    private static final Duration GROUP_TIME = Duration.ofMinutes(5);
    // If at most this much of the newest message is hidden (in pixels, about one message), the reader
    // counts as being at the bottom and the chat follows new messages.
    static final double NEAR_BOTTOM = 80;

    // Needs to both read messages and listen for new ones.
    private ObservableConversation conversation;
    // The last shown message, to know if the next one continues its group.
    private Message lastMessage;
    private final ObservableList<ChatEntry> entries = FXCollections.observableArrayList();
    private final ListView<ChatEntry> listView = new ListView<>(entries);
    // Shown when messages arrive while the reader is further up. Jumps to the newest message.
    private final Button newMessagesButton = new Button("↓ New messages");

    public ChatLogWindow() {
        this.setMaxHeight(Double.MAX_VALUE);
        listView.getStyleClass().add("message-list");
        listView.setCellFactory(list -> new ChatEntryCell());
        // Messages are read, not chosen, so the list never takes the focus.
        listView.setFocusTraversable(false);
        // Scrolling down to the newest message yourself also means you have seen them.
        listView.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (flow() != null) {
                flow().positionProperty().addListener((o, oldPosition, newPosition) -> {
                    if (isNearBottom()) {
                        hideNewMessagesButton();
                    }
                });
            }
        });

        newMessagesButton.getStyleClass().add("new-messages");
        newMessagesButton.setOnAction(event -> scrollToNewest());
        StackPane.setAlignment(newMessagesButton, Pos.BOTTOM_CENTER);
        hideNewMessagesButton();

        getChildren().addAll(listView, newMessagesButton);
    }

    @Override
    public void onMessageAdded(Message message) {
        // Checked before the message is added, which makes it the newest one.
        boolean wasAtBottom = isNearBottom();
        showMessage(message);
        if (wasAtBottom) {
            scrollToNewest();
        } else {
            newMessagesButton.setVisible(true);
        }
    }

    public void detach() {
        if(conversation == null){return;}
        conversation.removeListener(this);
    }

    // Stops listening to the old conversation and shows the new one (null shows nothing).
    // Another channel always opens at its newest message, wherever the last one was scrolled to.
    public void showConversation(String channelName, boolean isPrivate, ObservableConversation conversation) {
        detach();
        this.conversation = conversation;
        lastMessage = null;
        entries.clear();
        hideNewMessagesButton();
        if (conversation == null) {return;}
        entries.add(new ChatEntry.Intro(channelName, isPrivate));
        conversation.addListener(this);
        for (Message message : conversation.getMessages()) {
            showMessage(message);
        }
        scrollToNewest();
    }

    // What the list shows, for the tests.
    List<ChatEntry> entries() {
        return List.copyOf(entries);
    }

    boolean isNewMessagesButtonShown() {
        return newMessagesButton.isVisible();
    }

    // True if at most NEAR_BOTTOM pixels of the newest message are hidden below the visible part.
    // Also true before the list is shown, and when everything fits.
    boolean isNearBottom() {
        VirtualFlow<?> flow = flow();
        IndexedCell<?> last = flow == null ? null : flow.getLastVisibleCell();
        if (last == null) {
            return true;
        }
        if (last.getIndex() < entries.size() - 1) {
            return false;
        }
        Bounds lastInFlow = flow.sceneToLocal(last.localToScene(last.getBoundsInLocal()));
        return lastInFlow.getMaxY() - flow.getHeight() <= NEAR_BOTTOM;
    }

    private void showMessage(Message message) {
        entries.add(new ChatEntry.Text(message, startsGroup(message)));
        lastMessage = message;
    }

    private void scrollToNewest() {
        if (!entries.isEmpty()) {
            listView.scrollTo(entries.size() - 1);
        }
        hideNewMessagesButton();
    }

    private void hideNewMessagesButton() {
        newMessagesButton.setVisible(false);
    }

    // The list's scrolling part, made by its skin. null until the list has a skin.
    private VirtualFlow<?> flow() {
        return listView.lookup(".virtual-flow") instanceof VirtualFlow<?> flow ? flow : null;
    }

    private boolean startsGroup(Message message) {
        return lastMessage == null
                || startsGroup(lastMessage.getSender(), lastMessage.getTime(), message.getSender(), message.getTime());
    }

    // A message starts a new group if someone else sent it, or if more than GROUP_TIME has passed.
    // Takes the values instead of two Messages, so the rule can be tested with any times
    // (a Message always gets the current time).
    static boolean startsGroup(String previousSender, LocalDateTime previousTime, String sender, LocalDateTime time) {
        return !Objects.equals(previousSender, sender)
                || Duration.between(previousTime, time).compareTo(GROUP_TIME) > 0;
    }
}
