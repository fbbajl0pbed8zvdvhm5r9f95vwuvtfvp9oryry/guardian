package net.minecraft.network.protocol.game;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public final class ServerboundConfigurationAcknowledgedPacket extends Record implements Packet<ServerGamePacketListener> {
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

    public final String toString() {
        return this.toString<invokedynamic>(this);
    }

    public final int hashCode() {
        return this.hashCode<invokedynamic>(this);
    }

    public final boolean equals(Object object) {
        return this.equals<invokedynamic>(this, object);
    }
}

