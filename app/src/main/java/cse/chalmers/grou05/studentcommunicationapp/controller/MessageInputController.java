package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Attachment;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput.PickedFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for sending messages, with or without files, from the text input to the chat.
 * Registers its handlers on the {@link MessageInput}. The channel and the sender are read from
 * the {@link Model} on each send, so they always belong to the active workspace.
 * @author Alfred
 */
public class MessageInputController {
    private final Model model;
    private final MessageInput input;
    // The files picked to go with the next message, in the order they were picked.
    private final List<Attachment> pendingAttachments = new ArrayList<>();

    public MessageInputController(Model model, MessageInput input) {
        this.model = model;
        this.input = input;
        input.setOnSend(this::sendMessage);
        input.setOnAttach(this::attach);
        input.setOnRemoveAttachment(this::removeAttachment);
    }

    private void sendMessage(String text) throws IllegalArgumentException {
        // The input is disabled when no channel is open, so there is normally always one.
        if (model.getActiveChannel() == null) {
            return;
        }
        // Nothing written and no files: nothing to send, which isn't an error.
        if (text.isBlank() && pendingAttachments.isEmpty()) {
            return;
        }
        Profile sender = model.getActiveProfile();
        if(!model.getActiveWorkspace().canPost(model.getActiveProfile(), model.getActiveChannel())) {
            throw new IllegalArgumentException("Can't post to channel");
        } else {
            model.getActiveChannel().getChatlog().addMessage(new Message(text, sender, pendingAttachments));
            pendingAttachments.clear();
            input.messageSent();
        }
    }

    // Every file that can be added is, also when another one in the same pick can't.
    // The size is checked before a file is read, so a huge file is never loaded into memory.
    private void attach(List<Path> files) {
        List<String> errors = new ArrayList<>();
        for (Path file : files) {
            String name = file.getFileName().toString();
            try {
                Attachment.checkSize(Files.size(file));
                pendingAttachments.add(new Attachment(name, Files.readAllBytes(file)));
            } catch (IllegalArgumentException e) {
                errors.add(name + ": " + e.getMessage());
            } catch (IOException e) {
                errors.add(name + ": could not read the file");
            }
        }
        showPendingAttachments();
        if (!errors.isEmpty()) {
            input.showError(String.join("\n", errors));
        }
    }

    private void removeAttachment(int index) {
        if (index >= 0 && index < pendingAttachments.size()) {
            pendingAttachments.remove(index);
        }
        showPendingAttachments();
    }

    // Images get their content too, so the view can show a small preview.
    private void showPendingAttachments() {
        input.showAttachments(pendingAttachments.stream()
                .map(file -> new PickedFile(file.getFileName(), file.getSize(),
                        file.isImage() ? file.getContent() : null))
                .toList());
    }
}
