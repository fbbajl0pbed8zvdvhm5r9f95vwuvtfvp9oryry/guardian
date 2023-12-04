package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundDisconnectPacket implements Packet<ClientCommonPacketListener> {
    private final Component reason;

    public ClientboundDisconnectPacket(Component reason) {
        this.reason = reason;
    }

    public ClientboundDisconnectPacket(FriendlyByteBuf buffer) {
        this.reason = buffer.readComponentTrusted();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeComponent(this.reason);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientCommonPacketListener handler) {
        handler.handleDisconnect(this);
    }

    public Component getReason() {
        return this.reason;
    }
}

