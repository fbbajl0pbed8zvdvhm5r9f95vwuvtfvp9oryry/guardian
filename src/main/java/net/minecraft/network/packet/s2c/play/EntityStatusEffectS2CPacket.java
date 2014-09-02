package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityStatusEffectS2CPacket implements Packet {
    private int entityId;
    private byte effectId;
    private byte amplifier;
    private int duration;
    private byte flags;

    public EntityStatusEffectS2CPacket() {
    }

    public EntityStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.entityId = var1;
        this.effectId = (byte)(var2.getEffectId() & 0xFF);
        this.amplifier = (byte)(var2.getAmplifier() & 0xFF);
        if (var2.getDuration() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = var2.getDuration();
        }

        this.flags = (byte)(var2.shouldShowParticles() ? 1 : 0);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.effectId = var1.readByte();
        this.amplifier = var1.readByte();
        this.duration = var1.readVarInt();
        this.flags = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeByte(this.effectId);
        var1.writeByte(this.amplifier);
        var1.writeVarInt(this.duration);
        var1.writeByte(this.flags);
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.duration == 32767;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityPotionEffect(this);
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
    public byte getAmplifier() {
        return this.amplifier;
    }

    @Environment(EnvType.CLIENT)
    public int getDuration() {
        return this.duration;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldShowParticles() {
        return this.flags != 0;
    }
}

