// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: De paketsorter som klient och server skickar till varandra.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.protocol;

/**
 * The kinds of packets in the chat protocol.
 *
 * <ul>
 *   <li>{@link #JOIN}  client → server: {@code name} = the user's identity (unique, shown in the user list).</li>
 *   <li>{@link #MSG}   both ways: {@code channel}, {@code text}, {@code name} = the sender's display
 *                      name (the workspace profile's name) and {@code titles} = the profile's titles.</li>
 *   <li>{@link #USERS} server → client: {@code users} = the identities of everyone connected right now.</li>
 *   <li>{@link #ERROR} server → client: {@code text} = what went wrong (for example a name that is taken).</li>
 * </ul>
 */
public enum PacketType {
    JOIN,
    MSG,
    USERS,
    ERROR
}
