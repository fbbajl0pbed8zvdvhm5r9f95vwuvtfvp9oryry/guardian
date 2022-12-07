package net.minecraft.network.protocol.game;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffect;

public class ServerboundSetBeaconPacket implements Packet<ServerGamePacketListener> {
    private final Optional<MobEffect> primary;
    private final Optional<MobEffect> secondary;

    public ServerboundSetBeaconPacket(Optional<MobEffect> primary, Optional<MobEffect> secondary) {
        this.primary = primary;
        this.secondary = secondary;
    }

    public ServerboundSetBeaconPacket(FriendlyByteBuf buffer) {
        this.primary = buffer.readOptional(friendlyByteBuf -> friendlyByteBuf.readById(BuiltInRegistries.MOB_EFFECT));
        this.secondary = buffer.readOptional(friendlyByteBuf -> friendlyByteBuf.readById(BuiltInRegistries.MOB_EFFECT));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeOptional(this.primary, (friendlyByteBuf, mobEffect) -> friendlyByteBuf.writeId(BuiltInRegistries.MOB_EFFECT, mobEffect));
        buffer.writeOptional(this.secondary, (friendlyByteBuf, mobEffect) -> friendlyByteBuf.writeId(BuiltInRegistries.MOB_EFFECT, mobEffect));
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSetBeaconPacket(this);
    }

    public Optional<MobEffect> getPrimary() {
        return this.primary;
    }

    public Optional<MobEffect> getSecondary() {
        return this.secondary;
    }
}

