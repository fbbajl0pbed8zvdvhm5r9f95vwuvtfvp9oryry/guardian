package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.network.PacketHandler;

public class EntityStatusEffectPacket extends Packet {
    public int id;
    public byte effect;
    public byte amplifier;
    public short duration;

    public EntityStatusEffectPacket() {
    }

    public EntityStatusEffectPacket(int var1, StatusEffectInstance var2) {
        this.id = var1;
        this.effect = (byte)(var2.getId() & 0xFF);
        this.amplifier = (byte)(var2.getAmplifier() & 0xFF);
        if (var2.getDuration() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = (short)var2.getDuration();
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.effect = var1.readByte();
        this.amplifier = var1.readByte();
        this.duration = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.effect);
        var1.writeByte(this.amplifier);
        var1.writeShort(this.duration);
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.duration == 32767;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityStatusEffect(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityStatusEffectPacket var2 = (EntityStatusEffectPacket)var1;
        return var2.id == this.id && var2.effect == this.effect;
    }
}

