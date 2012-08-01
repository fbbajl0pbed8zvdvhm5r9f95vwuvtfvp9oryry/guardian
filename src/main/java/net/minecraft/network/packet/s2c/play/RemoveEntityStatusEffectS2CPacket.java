package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class RemoveEntityStatusEffectS2CPacket extends Packet {
    public int entityId;
    public byte effectId;

    public RemoveEntityStatusEffectS2CPacket() {
    }

    public RemoveEntityStatusEffectS2CPacket(int var1, StatusEffectInstance var2) {
        this.entityId = var1;
        this.effectId = (byte)(var2.getEffectId() & 0xFF);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.effectId = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(this.effectId);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onRemoveEntityStatusEffect(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

