package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// Shows one ChatEntry. The list only makes cells for the rows that are visible and reuses them
// while scrolling, so a channel with thousands of messages doesn't make thousands of views.
class ChatEntryCell extends ListCell<ChatEntry> {
    ChatEntryCell() {
        getStyleClass().add("chat-entry-cell");
        // Lets the list decide the width, so long messages wrap instead of making the list wider.
        setPrefWidth(0);
    }

    @Override
    protected void updateItem(ChatEntry entry, boolean empty) {
        super.updateItem(entry, empty);
        setText(null);
        setGraphic(empty || entry == null ? null : viewFor(entry));
    }

    private static Node viewFor(ChatEntry entry) {
        return switch (entry) {
            case ChatEntry.Intro intro -> createIntro(intro.channelName(), intro.isPrivate());
            case ChatEntry.Text text -> new MessageView(text.message(), text.startsGroup());
        };
    }

    // Shown above the first message, so an empty channel doesn't look broken.
    private static VBox createIntro(String channelName, boolean isPrivate) {
        ChannelSymbol symbol = new ChannelSymbol();
        symbol.show(isPrivate);
        StackPane icon = new StackPane(symbol);
        icon.getStyleClass().add("channel-intro-icon");
        Label name = new Label(isPrivate ? channelName : "#" + channelName);
        name.getStyleClass().add("channel-intro-title");
        Label text = new Label(isPrivate
                ? "This is the beginning of " + channelName + ". It's private: only invited members can see it."
                : "This is the beginning of #" + channelName + ".");
        text.getStyleClass().add("channel-intro-text");
        text.setWrapText(true);

        VBox intro = new VBox(icon, name, text);
        intro.getStyleClass().add("channel-intro");
        return intro;
    }
}
