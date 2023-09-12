package net.minecraft.network.protocol.game;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ServerboundConfigurationAcknowledgedPacket() implements Packet<ServerGamePacketListener> {
    public ServerboundConfigurationAcknowledgedPacket(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public ServerboundConfigurationAcknowledgedPacket() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleConfigurationAcknowledged(this);
    }

    public ConnectionProtocol nextProtocol() {
        return ConnectionProtocol.CONFIGURATION;
    }
}

