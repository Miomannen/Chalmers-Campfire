package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;

import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;

/** Shows one {@link ChatEntry}. The list reuses a few cells while scrolling, so long channels stay fast.*/
class ChatEntryCell extends ListCell<ChatEntry> {
    private final LinkOpener linkOpener;
    private final AttachmentSaver saver;
    private final Consumer<Profile> onOpenProfile;

    ChatEntryCell(LinkOpener linkOpener, AttachmentSaver saver, Consumer<Profile> onOpenProfile) {
        this.linkOpener = linkOpener;
        this.saver = saver;
        this.onOpenProfile = onOpenProfile;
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

    private Node viewFor(ChatEntry entry) {
        return switch (entry) {
            case ChatEntry.Intro intro -> createIntro(intro.channelName(), intro.isPrivate());
            case ChatEntry.DirectIntro intro -> createDirectIntro(intro.otherName());
            case ChatEntry.Text text -> new MessageView(text.message(), text.startsGroup(), linkOpener, saver, onOpenProfile);
        };
    }

    /** Like a channel's intro, but with the other person's avatar instead of the channel's symbol.*/
    private static VBox createDirectIntro(String otherName) {
        Avatar avatar = new Avatar();
        avatar.showName(otherName);
        avatar.getStyleClass().add("direct-intro-avatar");
        Label name = new Label(otherName);
        name.getStyleClass().add("channel-intro-title");
        Label text = new Label("This is the beginning of your direct messages with " + otherName
                + ". Only the two of you can see them.");
        text.getStyleClass().add("channel-intro-text");
        text.setWrapText(true);

        VBox intro = new VBox(avatar, name, text);
        intro.getStyleClass().add("channel-intro");
        return intro;
    }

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
