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
 *   <li>{@link #JOIN}    client → server: {@code name} = the wanted user name.</li>
 *   <li>{@link #MSG}     client → server: {@code text}. Server → client: {@code name} = sender,
 *                        {@code titles} = the sender's titles, {@code text}.</li>
 *   <li>{@link #PROFILE} client → server: {@code name} and {@code titles} after a change in the
 *                        profile settings. Answered with USERS if the name changed, or ERROR.</li>
 *   <li>{@link #USERS}   server → client: {@code users} = everyone who is connected right now.</li>
 *   <li>{@link #ERROR}   server → client: {@code text} = what went wrong (for example a name that is taken).</li>
 * </ul>
 */
public enum PacketType {
    JOIN,
    MSG,
    PROFILE,
    USERS,
    ERROR
}
