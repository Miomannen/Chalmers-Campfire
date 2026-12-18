package cse.chalmers.grou05.studentcommunicationapp.view.memberView;

import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A panel to the right of the chat with the members of the open channel, admins first.
 * Shown and hidden with the members button in the chat header (see View).
 */
public class ChannelMembersPanel extends VBox implements ChannelMembersDisplay {
    private final Label heading = new Label();
    private final ObservableList<ChannelMemberRow> members = FXCollections.observableArrayList();
    private final ListView<ChannelMemberRow> memberList = new ListView<>(members);
    /** How many members are shown, also while the panel is hidden, e.g. for the count on the members button. */
    private final ReadOnlyIntegerWrapper memberCount = new ReadOnlyIntegerWrapper(0);
    /** Does nothing until a controller sets it. */
    private Consumer<String> onOpenMember = id -> {};

    public ChannelMembersPanel() {
        getStyleClass().add("members-panel");
        heading.getStyleClass().add("members-heading");

        memberList.getStyleClass().add("members-list");
        memberList.setCellFactory(list -> new ChannelMemberCell(id -> onOpenMember.accept(id)));
        memberList.setPlaceholder(new Label("No members"));
        // The members are clicked to open their profile, never chosen.
        memberList.setFocusTraversable(false);
        memberList.setSelectionModel(null);
        ListNavigation.disableKeyboardNavigation(memberList);
        VBox.setVgrow(memberList, Priority.ALWAYS);

        getChildren().addAll(heading, memberList);
        showMembers(List.of());
        setOpen(false);
    }

    @Override
    public void showMembers(List<ChannelMemberRow> newMembers) {
        heading.setText("MEMBERS — " + newMembers.size());
        members.setAll(newMembers);
        memberCount.set(newMembers.size());
    }

    /** How many members are shown. Changes every time new members are shown. */
    public ReadOnlyIntegerProperty memberCountProperty() {
        return memberCount.getReadOnlyProperty();
    }

    @Override
    public void setOnOpenMember(Consumer<String> handler) {
        onOpenMember = Objects.requireNonNull(handler);
    }

    /** Shows or hides the panel. */
    public void setShown(boolean shown) {
        setOpen(shown);
    }

    /** Shows the panel if it's hidden, and hides it if it's shown. */
    public void toggle() {
        setOpen(!isOpen());
    }

    public boolean isOpen() {
        return isVisible();
    }

    // A hidden panel takes no space, so the chat gets the whole width.
    private void setOpen(boolean open) {
        setVisible(open);
        setManaged(open);
    }
}
