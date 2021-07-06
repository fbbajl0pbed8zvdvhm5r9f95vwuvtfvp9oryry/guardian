package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.CombatTracker;

public class ClientboundPlayerCombatKillPacket implements Packet<ClientGamePacketListener> {
    private final int playerId;
    private final int killerId;
    private final Component message;

    public ClientboundPlayerCombatKillPacket(CombatTracker combatTracker, Component message) {
        this(combatTracker.getMob().getId(), combatTracker.getKillerId(), message);
    }

    public ClientboundPlayerCombatKillPacket(int playerId, int killerId, Component message) {
        this.playerId = playerId;
        this.killerId = killerId;
        this.message = message;
    }

    public ClientboundPlayerCombatKillPacket(FriendlyByteBuf buffer) {
        this.playerId = buffer.readVarInt();
        this.killerId = buffer.readInt();
        this.message = buffer.readComponent();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.playerId);
        buffer.writeInt(this.killerId);
        buffer.writeComponent(this.message);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerCombatKill(this);
    }

    /**
     * Whether decoding errors will be ignored for this packet.
     */
    @Override
    public boolean isSkippable() {
        return true;
    }

    public int getKillerId() {
        return this.killerId;
    }

    public int getPlayerId() {
        return this.playerId;
    }

    public Component getMessage() {
        return this.message;
    }
}

