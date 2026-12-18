package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLogListener;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;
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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The messages of the open channel. Follows new messages only when the reader is at the bottom,
 * otherwise a "New messages" button shows up.
 * Follows the senders' profiles, so a changed name or title shows up in their messages right away.
 */
public class ChatLogWindow extends StackPane implements ChatLogListener {
    /** Messages from the same sender closer than this are shown as one group.*/
    private static final Duration GROUP_TIME = Duration.ofMinutes(5);
    /** How much of the newest message (in pixels) may be hidden for the chat to still follow new ones.*/
    static final double NEAR_BOTTOM = 80;

    // Needs to both read messages and listen for new ones.
    private ObservableConversation conversation;
    // The last shown message, to know if the next one continues its group.
    private Message lastMessage;
    private final ObservableList<ChatEntry> entries = FXCollections.observableArrayList();
    private final ListView<ChatEntry> listView = new ListView<>(entries);
    private final Button newMessagesButton = new Button("↓ New messages");
    // The senders of the shown messages. Each one is followed once, however many messages they have sent.
    private final Set<Profile> followedSenders = new HashSet<>();
    // Redraws the visible messages, which read the sender's name and titles again.
    // A field, so the same listener can be removed again.
    private final ProfileListener senderChanged = listView::refresh;

    /** {@link LinkOpener} opens the links in the messages,
     * saver saves their files and onOpenProfile opens a sender's profile.*/
    public ChatLogWindow(LinkOpener linkOpener, AttachmentSaver saver, Consumer<Profile> onOpenProfile) {
        this.setMaxHeight(Double.MAX_VALUE);
        listView.getStyleClass().add("message-list");
        listView.setCellFactory(list -> new ChatEntryCell(linkOpener, saver, onOpenProfile));
        // Messages are read, not chosen, so the list never takes the focus.
        listView.setFocusTraversable(false);
        // and can't be selected either. Selecting a message rebuilt it while the mouse button was down,
        // so the link under the mouse was replaced and the first click on a link was lost.
        listView.setSelectionModel(null);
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
        stopFollowingSenders();
        if(conversation == null){return;}
        conversation.removeListener(this);
    }

    /** Called to stop profiles from redrawing a conversation that is no longer shown.*/
    private void stopFollowingSenders() {
        for (Profile sender : followedSenders) {
            sender.removeListener(senderChanged);
        }
        followedSenders.clear();
    }

    /** Stops listening to the old conversation and shows the new one (null shows nothing).*/
    public void showConversation(String channelName, boolean isPrivate, ObservableConversation conversation) {
        show(new ChatEntry.Intro(channelName, isPrivate), conversation);
    }

    /** Shows a direct message, which starts with an intro about the other person instead of a channel.*/
    public void showDirectMessage(String otherName, ObservableConversation conversation) {
        show(new ChatEntry.DirectIntro(otherName), conversation);
    }

    private void show(ChatEntry intro, ObservableConversation conversation) {
        detach();
        this.conversation = conversation;
        lastMessage = null;
        entries.clear();
        hideNewMessagesButton();
        if (conversation == null) {return;}
        entries.add(intro);
        conversation.addListener(this);
        for (Message message : conversation.getMessages()) {
            showMessage(message);
        }
        scrollToNewest();
    }

    // For the tests.
    List<ChatEntry> entries() {
        return List.copyOf(entries);
    }

    Set<Profile> followedSenders() {
        return Set.copyOf(followedSenders);
    }

    boolean isNewMessagesButtonShown() {
        return newMessagesButton.isVisible();
    }

    /** Also true before the list is shown, and when everything fits.*/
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
        if (followedSenders.add(message.getSender())) {
            message.getSender().addListener(senderChanged);
        }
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

    /** null until the list has a skin.*/
    private VirtualFlow<?> flow() {
        return listView.lookup(".virtual-flow") instanceof VirtualFlow<?> flow ? flow : null;
    }

    private boolean startsGroup(Message message) {
        return lastMessage == null
                || startsGroup(lastMessage.getSender().getName(), lastMessage.getTime(), message.getSender().getName(), message.getTime());
    }

    /** Takes the values instead of two {@link Message}, so it can be tested with any times
     * (a {@link Message} always gets the current time).*/
    static boolean startsGroup(String previousSender, LocalDateTime previousTime, String sender, LocalDateTime time) {
        return !Objects.equals(previousSender, sender)
                || Duration.between(previousTime, time).compareTo(GROUP_TIME) > 0;
    }
}
