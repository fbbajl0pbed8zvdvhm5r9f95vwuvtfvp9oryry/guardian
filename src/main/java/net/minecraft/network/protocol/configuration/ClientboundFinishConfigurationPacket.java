package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientboundFinishConfigurationPacket() implements Packet<ClientConfigurationPacketListener> {
    public ClientboundFinishConfigurationPacket(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public ClientboundFinishConfigurationPacket() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(ClientConfigurationPacketListener clientConfigurationPacketListener) {
        clientConfigurationPacketListener.handleConfigurationFinished(this);
    }

    public ConnectionProtocol nextProtocol() {
        return ConnectionProtocol.PLAY;
    }
}

