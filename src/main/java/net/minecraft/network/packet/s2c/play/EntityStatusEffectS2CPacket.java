package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityStatusEffectS2CPacket extends Packet {
    public int entityId;
    public byte effectId;
    public byte amplifier;
    public short duration;

    public EntityStatusEffectS2CPacket() {
    }

    public EntityStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.entityId = var1;
        this.effectId = (byte)(var2.getEffectId() & 0xFF);
        this.amplifier = (byte)(var2.getAmplifier() & 0xFF);
        if (var2.getDuration() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = (short)var2.getDuration();
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.effectId = var1.readByte();
        this.amplifier = var1.readByte();
        this.duration = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(this.effectId);
        var1.writeByte(this.amplifier);
        var1.writeShort(this.duration);
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.duration == 32767;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityStatusEffect(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityStatusEffectS2CPacket var2 = (EntityStatusEffectS2CPacket)var1;
        return var2.entityId == this.entityId && var2.effectId == this.effectId;
    }
}

