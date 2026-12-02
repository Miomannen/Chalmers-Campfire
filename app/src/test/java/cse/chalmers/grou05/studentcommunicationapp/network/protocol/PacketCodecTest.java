// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar att paket överlever en runda JSON fram och tillbaka och att trasig data avvisas.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.protocol;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PacketCodecTest {

    private static Packet roundTrip(Packet packet) {
        return PacketCodec.fromJson(PacketCodec.toJson(packet));
    }

    @Test
    void everyPacketTypeSurvivesARoundTrip() {
        List<Packet> packets = List.of(
                Packet.join("Victor"),
                Packet.chat("00", "Hej!"),
                Packet.message("Victor", "00", "Hej på dig, åäö 🙂 \"citat\"\nny rad", List.of()),
                Packet.message("Victor", "00", "Hej", List.of("TA", "Kursansvarig")),
                Packet.profile("Victor B", List.of("TA")),
                Packet.users(List.of("Anna", "Victor")),
                Packet.users(List.of()),
                Packet.error("Namnet är upptaget"));
        for (Packet packet : packets) {
            assertEquals(packet, roundTrip(packet));
        }
    }

    @Test
    void jsonUsesTheTypeName() {
        String json = PacketCodec.toJson(Packet.join("Victor"));
        assertEquals("{\"type\":\"JOIN\",\"name\":\"Victor\",\"users\":[],\"titles\":[]}", json);
    }

    @Test
    void missingUsersBecomesAnEmptyList() {
        Packet packet = PacketCodec.fromJson("{\"type\":\"USERS\"}");
        assertEquals(List.of(), packet.users());
    }

    @Test
    void unknownFieldsAreIgnored() {
        Packet packet = PacketCodec.fromJson("{\"type\":\"JOIN\",\"name\":\"Victor\",\"extra\":1}");
        assertEquals(Packet.join("Victor"), packet);
    }

    @Test
    void invalidInputIsRejectedWithIllegalArgumentException() {
        List<String> bad = List.of(
                "",
                "inte json",
                "[1,2,3]",
                "{}",
                "{\"type\":\"NOPE\"}",
                "{\"type\":\"JOIN\"}",
                "{\"type\":\"PROFILE\",\"titles\":[\"TA\"]}",
                "{\"type\":\"MSG\",\"name\":\"Victor\",\"text\":\"hej\"}",
                "{\"type\":\"ERROR\"}");
        for (String json : bad) {
            assertThrows(IllegalArgumentException.class, () -> PacketCodec.fromJson(json), json);
        }
    }
}
