package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class ClientboundUpdateMobEffectPacket implements Packet<ClientGamePacketListener> {
    private static final int FLAG_AMBIENT = 1;
    private static final int FLAG_VISIBLE = 2;
    private static final int FLAG_SHOW_ICON = 4;
    private final int entityId;
    private final byte effectId;
    private final byte effectAmplifier;
    private final int effectDurationTicks;
    private final byte flags;

    public ClientboundUpdateMobEffectPacket(int entityId, MobEffectInstance effectInstance) {
        this.entityId = entityId;
        this.effectId = (byte)(MobEffect.getId(effectInstance.getEffect()) & 0xFF);
        this.effectAmplifier = (byte)(effectInstance.getAmplifier() & 0xFF);
        if (effectInstance.getDuration() > 32767) {
            this.effectDurationTicks = 32767;
        } else {
            this.effectDurationTicks = effectInstance.getDuration();
        }

        byte b = 0;
        if (effectInstance.isAmbient()) {
            b = (byte)(b | 1);
        }

        if (effectInstance.isVisible()) {
            b = (byte)(b | 2);
        }

        if (effectInstance.showIcon()) {
            b = (byte)(b | 4);
        }

        this.flags = b;
    }

    public ClientboundUpdateMobEffectPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.effectId = buffer.readByte();
        this.effectAmplifier = buffer.readByte();
        this.effectDurationTicks = buffer.readVarInt();
        this.flags = buffer.readByte();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeByte(this.effectId);
        buffer.writeByte(this.effectAmplifier);
        buffer.writeVarInt(this.effectDurationTicks);
        buffer.writeByte(this.flags);
    }

    public boolean isSuperLongDuration() {
        return this.effectDurationTicks == 32767;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateMobEffect(this);
    }

    public int getEntityId() {
        return this.entityId;
    }

    public byte getEffectId() {
        return this.effectId;
    }

    public byte getEffectAmplifier() {
        return this.effectAmplifier;
    }

    public int getEffectDurationTicks() {
        return this.effectDurationTicks;
    }

    public boolean isEffectVisible() {
        return (this.flags & 2) == 2;
    }

    public boolean isEffectAmbient() {
        return (this.flags & 1) == 1;
    }

    public boolean effectShowsIcon() {
        return (this.flags & 4) == 4;
    }
}

