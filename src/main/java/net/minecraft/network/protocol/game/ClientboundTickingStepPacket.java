package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.TickRateManager;

public record ClientboundTickingStepPacket(int tickSteps) implements Packet<ClientGamePacketListener> {
    public ClientboundTickingStepPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }

    public static ClientboundTickingStepPacket from(TickRateManager tickRateManager) {
        return new ClientboundTickingStepPacket(tickRateManager.frozenTicksToRun());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.tickSteps);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleTickingStep(this);
    }
}

