// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Gör om Packet till JSON och tillbaka – det enda stället i projektet som använder Gson.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.protocol;

import com.google.gson.Gson;

import java.util.Objects;

/**
 * Converts {@link Packet}s to and from JSON text.
 *
 * <p>Example: {@code {"type":"MSG","name":"Victor","text":"Hej!","users":[]}}
 *
 * <p>Converting to {@code model.Message} is done in the client, not here, so that the
 * protocol (and thereby the server) does not depend on the model.
 */
public final class PacketCodec {

    // Gson is thread safe, so one shared instance is enough for both client and server.
    private static final Gson GSON = new Gson();

    private PacketCodec() {
    }

    public static String toJson(Packet packet) {
        return GSON.toJson(Objects.requireNonNull(packet));
    }

    /**
     * Reads one packet from JSON.
     *
     * @throws IllegalArgumentException if the text is not valid JSON or not a valid packet
     *         (missing type, unknown type, missing required field). Data from the network can be
     *         anything, so callers should catch this and ignore or reject the packet.
     */
    public static Packet fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Empty packet");
        }
        Packet packet;
        try {
            packet = GSON.fromJson(json, Packet.class);
        } catch (RuntimeException e) {
            // Gson throws JsonSyntaxException for bad JSON, and wraps exceptions
            // from Packet's constructor (missing fields) in other RuntimeExceptions.
            throw new IllegalArgumentException("Invalid packet: " + json, e);
        }
        if (packet == null) {
            throw new IllegalArgumentException("Invalid packet: " + json);
        }
        return packet;
    }
}
