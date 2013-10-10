package net.minecraft.network;

import java.net.SocketAddress;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public interface NetworkConnection {
    @Environment(EnvType.CLIENT)
    void setProtocol(NetworkProtocol networkProtocol);

    void setListener(PacketHandler packetHandler);

    void send(Packet packet);

    void tick();

    SocketAddress getAddress();

    void disconnect(Text text);

    void setupEncryption(SecretKey secretKey);

    boolean isOpen();

    PacketHandler getListener();

    Text getDisconnectReason();

    boolean isLocal();
}

