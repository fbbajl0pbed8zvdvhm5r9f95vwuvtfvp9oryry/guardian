package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityStatusEffectS2CPacket implements Packet {
    private int id;
    private byte effect;
    private byte amplifier;
    private int duration;
    private byte flags;

    public EntityStatusEffectS2CPacket() {
    }

    public EntityStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.id = var1;
        this.effect = (byte)(var2.getId() & 0xFF);
        this.amplifier = (byte)(var2.getAmplifier() & 0xFF);
        if (var2.getDuration() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = var2.getDuration();
        }

        this.flags = (byte)(var2.hasParticles() ? 1 : 0);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.effect = var1.readByte();
        this.amplifier = var1.readByte();
        this.duration = var1.readVarInt();
        this.flags = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.effect);
        var1.writeByte(this.amplifier);
        var1.writeVarInt(this.duration);
        var1.writeByte(this.flags);
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.duration == 32767;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityStatusEffect(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public byte getEffect() {
        return this.effect;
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
    public boolean getParticles() {
        return this.flags != 0;
    }
}

