// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Ett paket i det format som skickas "på tråden", skilt från model.Message.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.protocol;

import java.util.List;
import java.util.Objects;

/**
 * One packet as it is sent over the network. Which fields are used depends on the
 * {@link PacketType}; unused fields are {@code null} (or empty lists for {@code users}/{@code titles}).
 * Use the static factory methods instead of the constructor, so the right fields are filled in.
 *
 * <p>This is deliberately separate from {@code model.Message}: the wire format can change
 * without the rest of the app noticing, and the server does not need to know about the model.
 */
public record Packet(PacketType type, String name, String text, List<String> users, List<String> titles) {

    /** The constructor checks that the fields required by the type are present. */
    public Packet {
        Objects.requireNonNull(type, "Packet has no type");
        users = users == null ? List.of() : List.copyOf(users);
        titles = titles == null ? List.of() : List.copyOf(titles);
        switch (type) {
            case JOIN, PROFILE -> Objects.requireNonNull(name, type + " needs a name");
            case MSG, ERROR -> Objects.requireNonNull(text, type + " needs a text");
            case USERS -> { /* users may be empty */ }
        }
    }

    /** Client → server: "I want to join with this name". */
    public static Packet join(String name) {
        return new Packet(PacketType.JOIN, name, null, null, null);
    }

    /** Client → server: a chat message. The server fills in the sender itself, so it can't be faked. */
    public static Packet message(String text) {
        return new Packet(PacketType.MSG, null, text, null, null);
    }

    /** Server → client: a chat message from {@code sender}, who has no titles. */
    public static Packet message(String sender, String text) {
        return message(sender, text, List.of());
    }

    /** Server → client: a chat message from {@code sender} with the sender's titles. */
    public static Packet message(String sender, String text, List<String> titles) {
        return new Packet(PacketType.MSG, sender, text, null, titles);
    }

    /** Client → server: my name and/or titles were changed in the profile settings. */
    public static Packet profile(String name, List<String> titles) {
        return new Packet(PacketType.PROFILE, name, null, null, titles);
    }

    /** Server → client: the list of everyone who is connected. */
    public static Packet users(List<String> users) {
        return new Packet(PacketType.USERS, null, null, users, null);
    }

    /** Server → client: something went wrong. */
    public static Packet error(String text) {
        return new Packet(PacketType.ERROR, null, text, null, null);
    }
}
