package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.TickRateManager;

public record ClientboundTickingStatePacket(float tickRate, boolean isFrozen) implements Packet<ClientGamePacketListener> {
    public ClientboundTickingStatePacket(FriendlyByteBuf buffer) {
        this(buffer.readFloat(), buffer.readBoolean());
    }

    public static ClientboundTickingStatePacket from(TickRateManager tickRateManager) {
        return new ClientboundTickingStatePacket(tickRateManager.tickrate(), tickRateManager.isFrozen());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.tickRate);
        buffer.writeBoolean(this.isFrozen);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleTickingState(this);
    }
}

