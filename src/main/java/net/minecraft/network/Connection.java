package net.minecraft.network;

import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;

public interface Connection {
    void setPacketListener(PacketListener listener);

    void send(Packet packet);

    /**
     * Wakes up the IO threads so they immediately start reading/writing queued packets.
     */
    void wakeThreads();

    void applyQueuedPackets();

    SocketAddress getAddress();

    void scheduleDisconnect();

    int getQueuedWorldUpdates();

    void disconnect(String reason, Object... args);

    @Environment(EnvType.CLIENT)
    void close();
}

