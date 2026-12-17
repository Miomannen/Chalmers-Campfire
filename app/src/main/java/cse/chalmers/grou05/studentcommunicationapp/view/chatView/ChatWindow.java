package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.function.Consumer;

/** The chat to the right of the sidebar: the open channel's name, its messages and the box to write in.*/
public class ChatWindow extends VBox implements ConversationDisplay, ProfileOpenDisplay {
    /** Set while a file is dragged over the chat, so it shows that it can be dropped there.*/
    private static final PseudoClass DRAG_OVER = PseudoClass.getPseudoClass("drag-over");

    private final ChannelSymbol channelSymbol = new ChannelSymbol();
    private final Label channelName = new Label();
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;
    // Does nothing until a controller sets it.
    private Consumer<Profile> onOpenProfile = profile -> {};

    /** Depends on the {@link cse.chalmers.grou05.studentcommunicationapp.model.Conversations} interface,<br>
     * not on a concrete {@link cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog} or on other views.
     * {@link LinkOpener} opens the links in the messages, and saver saves their files.*/
    public ChatWindow(LinkOpener linkOpener, AttachmentSaver saver){
        // The cells are made before a controller has set onOpenProfile, so they ask for the current one when clicked.
        chatLogWindow = new ChatLogWindow(linkOpener, saver, profile -> onOpenProfile.accept(profile));
        getStyleClass().add("chat-area");
        this.setMaxHeight(Double.MAX_VALUE);

        channelName.getStyleClass().add("chat-header-title");
        HBox header = new HBox(channelSymbol, channelName);
        header.getStyleClass().add("chat-header");

        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);
        this.getChildren().addAll(header, chatLogWindow, textWritingWindow);

        showNoConversation();
        acceptDroppedFiles();
    }

    /** Files dragged in from another program, e.g. Explorer, are picked like with the paperclip.
     * Only while a channel is open, since there is nowhere to send them otherwise.*/
    private void acceptDroppedFiles() {
        setOnDragOver(event -> {
            if (canTakeFiles(event)) {
                event.acceptTransferModes(TransferMode.COPY);
                pseudoClassStateChanged(DRAG_OVER, true);
            }
            event.consume();
        });
        setOnDragExited(event -> pseudoClassStateChanged(DRAG_OVER, false));
        setOnDragDropped(event -> {
            boolean taken = canTakeFiles(event);
            if (taken) {
                textWritingWindow.filesDropped(event.getDragboard().getFiles().stream().map(File::toPath).toList());
            }
            pseudoClassStateChanged(DRAG_OVER, false);
            event.setDropCompleted(taken);
            event.consume();
        });
    }

    private boolean canTakeFiles(DragEvent event) {
        return event.getDragboard().hasFiles() && !textWritingWindow.isDisabled();
    }

    @Override
    public void showConversation(String name, boolean isPrivate, ObservableConversation conversation) {
        channelSymbol.setVisible(true);
        channelSymbol.show(isPrivate);
        channelName.setText(name);
        chatLogWindow.showConversation(name, isPrivate, conversation);
        textWritingWindow.showPlaceholder(name, isPrivate);
        textWritingWindow.setDisable(false);
    }

    /** There is nowhere to send messages, so the input is disabled.*/
    @Override
    public void showNoConversation() {
        channelSymbol.setVisible(false);
        channelName.setText("No channel selected");
        chatLogWindow.showConversation(null, false, null);
        textWritingWindow.hidePlaceholder();
        textWritingWindow.setDisable(true);
    }

    /** Returns false if there is nowhere to write, e.g. no channel is open.*/
    public boolean startTyping(String text) {
        if (textWritingWindow.isDisabled()) {
            return false;
        }
        textWritingWindow.startTyping(text);
        return true;
    }

    @Override
    public void setOnOpenProfile(Consumer<Profile> handler) {
        this.onOpenProfile = handler;
    }

    public MessageInput getMessageInput() {
        return textWritingWindow;
    }
}
