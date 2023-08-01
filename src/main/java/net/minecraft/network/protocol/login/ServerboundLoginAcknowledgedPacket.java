package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public final class ServerboundLoginAcknowledgedPacket extends Record implements Packet<ServerLoginPacketListener> {
    public ServerboundLoginAcknowledgedPacket(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public ServerboundLoginAcknowledgedPacket() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(ServerLoginPacketListener serverLoginPacketListener) {
        serverLoginPacketListener.handleLoginAcknowledgement(this);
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

