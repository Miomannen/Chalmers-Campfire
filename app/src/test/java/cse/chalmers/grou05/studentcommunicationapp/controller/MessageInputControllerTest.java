package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput.PickedFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import static org.junit.jupiter.api.Assertions.*;

public class MessageInputControllerTest {
    private final Account account = new MainAccount("Account");
    private final TestWorkspace first = new TestWorkspace("A");
    private final TestWorkspace second = new TestWorkspace("B");
    private final Channel firstChannel = joinedChannel(first);
    private final Channel secondChannel = joinedChannel(second);
    private final FakeInput input = new FakeInput();
    private final Model model = new Model(account);

    public MessageInputControllerTest() {
        account.getProfile(first).setName("First name");
        account.getProfile(second).setName("Second name");
        account.getProfile(second).addTitle("Teacher");
        model.selectWorkspace(first);
        model.selectChannel(firstChannel);
        new MessageInputController(model, input);
    }

    @Test
    public void messageIsSentToActiveChannelWithActiveProfile() {
        input.onSend.accept("hello");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("hello", message.getText());
        assertEquals("First name", message.getSender().getName());
        assertEquals(List.of(), message.getSender().getTitles());
    }

    @Test
    public void senderChangesWithTheWorkspace() {
        model.selectWorkspace(second);
        model.selectChannel(secondChannel);

        input.onSend.accept("hello");

        Message message = secondChannel.getChatlog().getMessages().getFirst();
        assertEquals("Second name", message.getSender().getName());
        assertEquals(List.of("Teacher"), message.getSender().getTitles());
        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
    }

    @Test
    public void messageIsSentToTheOpenDirectMessage() {
        Account other = new MainAccount("Other");
        other.addWorkspace(first);
        DirectMessage directMessage = model.openDirectMessage(other, first);

        input.onSend.accept("hej");

        assertEquals("hej", directMessage.getChatlog().getMessages().getFirst().getText());
        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
    }

    @Test
    public void nothingIsSentWithoutActiveChannel() {
        model.selectWorkspace(second);

        input.onSend.accept("hello");

        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
        assertTrue(secondChannel.getChatlog().getMessages().isEmpty());
    }

    @Test
    public void cantPostToChannelOnceAccessIsRemoved(){
        input.onSend.accept("hello");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("hello", message.getText());

        first.revokeAccess(account.getProfile(first), firstChannel);
        assertThrows(IllegalArgumentException.class, () -> input.onSend.accept("Goodbye"));

        message = firstChannel.getChatlog().getMessages().getLast();
        assertEquals("hello", message.getText());
    }

    private Channel joinedChannel(TestWorkspace workspace) {
        Channel channel = new Channel("Channel", true);
        account.addWorkspace(workspace);
        workspace.addChannel(channel);
        workspace.joinChannel(account.getProfile(workspace), channel);
        return channel;
    }



    // --- files ---

    @TempDir
    Path folder;

    private Path file(String name, int size) throws IOException {
        return Files.write(folder.resolve(name), new byte[size]);
    }

    private List<String> shownNames() {
        return input.shown.stream().map(PickedFile::fileName).toList();
    }

    @Test
    public void pickedFilesAreShownAndSentWithTheText() throws IOException {
        input.onAttach.accept(List.of(file("notes.txt", 120), file("data.csv", 30)));

        assertEquals(List.of("notes.txt", "data.csv"), shownNames());
        assertEquals(120, input.shown.getFirst().sizeInBytes());

        input.onSend.accept("see the files");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("see the files", message.getText());
        assertEquals(List.of("notes.txt", "data.csv"),
                message.getAttachments().stream().map(Attachment::getFileName).toList());
        assertTrue(input.sent);
    }

    @Test
    public void filesPickedAtDifferentTimesAreSentTogether() throws IOException {
        input.onAttach.accept(List.of(file("a.txt", 1)));
        input.onAttach.accept(List.of(file("b.txt", 1)));

        input.onSend.accept("");

        assertEquals(2, firstChannel.getChatlog().getMessages().getFirst().getAttachments().size());
    }

    @Test
    public void imagesAreShownWithTheirContentForAPreview() throws IOException {
        Path image = Files.write(folder.resolve("photo.png"), new byte[]{1, 2, 3});

        input.onAttach.accept(List.of(image, file("notes.txt", 10)));

        assertArrayEquals(new byte[]{1, 2, 3}, input.shown.get(0).image());
        assertNull(input.shown.get(1).image());
    }

    @Test
    public void filesCanBeSentWithoutText() throws IOException {
        input.onAttach.accept(List.of(file("photo.png", 10)));

        input.onSend.accept("");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("", message.getText());
        assertEquals(1, message.getAttachments().size());
    }

    @Test
    public void theFilesAreOnlySentOnce() throws IOException {
        input.onAttach.accept(List.of(file("notes.txt", 10)));
        input.onSend.accept("first");

        input.onSend.accept("second");

        assertTrue(firstChannel.getChatlog().getMessages().getLast().getAttachments().isEmpty());
    }

    @Test
    public void nothingWrittenAndNoFileSendsNothing() {
        input.onSend.accept("");

        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
        assertFalse(input.sent);
    }

    @Test
    public void onlyTheRemovedFileIsTakenAway() throws IOException {
        input.onAttach.accept(List.of(file("a.txt", 1), file("b.txt", 1), file("c.txt", 1)));

        input.onRemoveAttachment.accept(1);

        assertEquals(List.of("a.txt", "c.txt"), shownNames());
        input.onSend.accept("");
        assertEquals(List.of("a.txt", "c.txt"), firstChannel.getChatlog().getMessages().getFirst()
                .getAttachments().stream().map(Attachment::getFileName).toList());
    }

    @Test
    public void anIndexThatIsGoneChangesNothing() throws IOException {
        input.onAttach.accept(List.of(file("a.txt", 1)));

        input.onRemoveAttachment.accept(5);

        assertEquals(List.of("a.txt"), shownNames());
    }

    // Made as a sparse file, so the test doesn't write 10 MB to the disk.
    @Test
    public void aTooLargeFileShowsAnErrorAndTheOthersAreStillAdded() throws IOException {
        Path large = folder.resolve("huge.zip");
        try (RandomAccessFile raf = new RandomAccessFile(large.toFile(), "rw")) {
            raf.setLength(Attachment.MAX_SIZE_BYTES + 1);
        }

        input.onAttach.accept(List.of(file("notes.txt", 10), large));

        assertEquals(List.of("notes.txt"), shownNames());
        assertTrue(input.error.contains("huge.zip"));
    }

    @Test
    public void aFileThatCantBeReadShowsAnError() {
        input.onAttach.accept(List.of(folder.resolve("missing.txt")));

        assertTrue(input.error.contains("missing.txt"));
        assertTrue(input.shown.isEmpty());
    }

    private static class FakeInput implements MessageInput {
        Consumer<String> onSend;
        Consumer<List<Path>> onAttach;
        IntConsumer onRemoveAttachment;
        List<PickedFile> shown = List.of();
        String error;
        boolean sent;

        @Override
        public void setOnSend(Consumer<String> handler) {
            this.onSend = handler;
        }

        @Override
        public void setOnAttach(Consumer<List<Path>> handler) {
            this.onAttach = handler;
        }

        @Override
        public void setOnRemoveAttachment(IntConsumer handler) {
            this.onRemoveAttachment = handler;
        }

        @Override
        public void showAttachments(List<PickedFile> files) {
            shown = files;
        }

        @Override
        public void showError(String message) {
            error = message;
        }

        @Override
        public void messageSent() {
            sent = true;
            shown = List.of();
            error = null;
        }
    }
}
