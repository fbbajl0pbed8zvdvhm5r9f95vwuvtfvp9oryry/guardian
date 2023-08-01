package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public final class ServerboundFinishConfigurationPacket extends Record implements Packet<ServerConfigurationPacketListener> {
    public ServerboundFinishConfigurationPacket(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public ServerboundFinishConfigurationPacket() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(ServerConfigurationPacketListener serverConfigurationPacketListener) {
        serverConfigurationPacketListener.handleConfigurationFinished(this);
    }

    public ConnectionProtocol nextProtocol() {
        return ConnectionProtocol.PLAY;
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

