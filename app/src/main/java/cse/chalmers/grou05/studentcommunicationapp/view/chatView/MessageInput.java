package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import java.util.function.Consumer;

// The only thing MessageInputController needs from the text input.
public interface MessageInput {
    void setOnSend(Consumer<String> handler);
}
