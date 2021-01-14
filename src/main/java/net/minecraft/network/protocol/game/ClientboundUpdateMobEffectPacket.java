package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class ClientboundUpdateMobEffectPacket implements Packet<ClientGamePacketListener> {
    private int entityId;
    private byte effectId;
    private byte effectAmplifier;
    private int effectDurationTicks;
    private byte flags;

    public ClientboundUpdateMobEffectPacket() {
    }

    public ClientboundUpdateMobEffectPacket(int entityId, MobEffectInstance effectInstance) {
        this.entityId = entityId;
        this.effectId = (byte)(MobEffect.getId(effectInstance.getEffect()) & 0xFF);
        this.effectAmplifier = (byte)(effectInstance.getAmplifier() & 0xFF);
        if (effectInstance.getDuration() > 32767) {
            this.effectDurationTicks = 32767;
        } else {
            this.effectDurationTicks = effectInstance.getDuration();
        }

        this.flags = 0;
        if (effectInstance.isAmbient()) {
            this.flags = (byte)(this.flags | 1);
        }

        if (effectInstance.isVisible()) {
            this.flags = (byte)(this.flags | 2);
        }

        if (effectInstance.showIcon()) {
            this.flags = (byte)(this.flags | 4);
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityId = friendlyByteBuf.readVarInt();
        this.effectId = friendlyByteBuf.readByte();
        this.effectAmplifier = friendlyByteBuf.readByte();
        this.effectDurationTicks = friendlyByteBuf.readVarInt();
        this.flags = friendlyByteBuf.readByte();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.entityId);
        buffer.writeByte(this.effectId);
        buffer.writeByte(this.effectAmplifier);
        buffer.writeVarInt(this.effectDurationTicks);
        buffer.writeByte(this.flags);
    }

    @Environment(EnvType.CLIENT)
    public boolean isSuperLongDuration() {
        return this.effectDurationTicks == 32767;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateMobEffect(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public byte getEffectId() {
        return this.effectId;
    }

    @Environment(EnvType.CLIENT)
    public byte getEffectAmplifier() {
        return this.effectAmplifier;
    }

    @Environment(EnvType.CLIENT)
    public int getEffectDurationTicks() {
        return this.effectDurationTicks;
    }

    @Environment(EnvType.CLIENT)
    public boolean isEffectVisible() {
        return (this.flags & 2) == 2;
    }

    @Environment(EnvType.CLIENT)
    public boolean isEffectAmbient() {
        return (this.flags & 1) == 1;
    }

    @Environment(EnvType.CLIENT)
    public boolean effectShowsIcon() {
        return (this.flags & 4) == 4;
    }
}

