// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Listar datorns egna IP-adresser, så den som hostar kan säga till de andra vad de ska skriva in.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.server;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Finds the addresses other computers can use to reach a server running on this computer. */
public final class LocalAddresses {

    private LocalAddresses() {
    }

    /**
     * All IPv4 addresses of this computer, except 127.0.0.1, as {@code ws://<ip>:<port>}.
     * On a phone hotspot or LAN it is usually the one starting with 192.168 or 172.20;
     * 100.x addresses are Tailscale.
     */
    public static List<String> webSocketAddresses(int port) {
        List<String> result = new ArrayList<>();
        try {
            for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nic.isUp() || nic.isLoopback()) {
                    continue;
                }
                for (InetAddress address : Collections.list(nic.getInetAddresses())) {
                    if (address instanceof Inet4Address) {
                        result.add("ws://" + address.getHostAddress() + ":" + port);
                    }
                }
            }
        } catch (SocketException e) {
            // Can't list the network cards; the user can still look up the address in the OS.
        }
        Collections.sort(result);
        return result;
    }
}
