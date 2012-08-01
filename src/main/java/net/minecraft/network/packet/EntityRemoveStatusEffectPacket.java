package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.network.PacketHandler;

public class EntityRemoveStatusEffectPacket extends Packet {
    public int id;
    public byte effect;

    public EntityRemoveStatusEffectPacket() {
    }

    public EntityRemoveStatusEffectPacket(int var1, StatusEffectInstance var2) {
        this.id = var1;
        this.effect = (byte)(var2.getId() & 0xFF);
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.effect = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.effect);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityRemoveStatusEffect(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

