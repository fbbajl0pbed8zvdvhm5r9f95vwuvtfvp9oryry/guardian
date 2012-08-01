package net.minecraft.network;

import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;

public interface Connection {
    void setListener(PacketHandler packetHandler);

    void send(Packet packet);

    void interrupt();

    void tick();

    SocketAddress getAddress();

    void close();

    int getBlockDataSendQueueSize();

    void disconnect(String string, Object... objects);

    @Environment(EnvType.CLIENT)
    void stop();
}

