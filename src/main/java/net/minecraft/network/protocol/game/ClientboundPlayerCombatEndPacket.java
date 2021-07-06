package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.CombatTracker;

public class ClientboundPlayerCombatEndPacket implements Packet<ClientGamePacketListener> {
    private final int killerId;
    private final int duration;

    public ClientboundPlayerCombatEndPacket(CombatTracker combatTracker) {
        this(combatTracker.getKillerId(), combatTracker.getCombatDuration());
    }

    public ClientboundPlayerCombatEndPacket(int killerId, int duration) {
        this.killerId = killerId;
        this.duration = duration;
    }

    public ClientboundPlayerCombatEndPacket(FriendlyByteBuf buffer) {
        this.duration = buffer.readVarInt();
        this.killerId = buffer.readInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.duration);
        buffer.writeInt(this.killerId);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerCombatEnd(this);
    }
}

