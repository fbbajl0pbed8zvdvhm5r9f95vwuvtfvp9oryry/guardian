package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityAttachS2CPacket extends Packet {
    public int field_6712;
    public int field_6713;
    public int field_2632;

    public EntityAttachS2CPacket() {
    }

    public EntityAttachS2CPacket(int var1, Entity var2, Entity var3) {
        this.field_6712 = var1;
        this.field_6713 = var2.id;
        this.field_2632 = var3 != null ? var3.id : -1;
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public void read(DataInput var1) {
        this.field_6713 = var1.readInt();
        this.field_2632 = var1.readInt();
        this.field_6712 = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.field_6713);
        var1.writeInt(this.field_2632);
        var1.writeByte(this.field_6712);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityAttach(this);
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityAttachS2CPacket var2 = (EntityAttachS2CPacket)var1;
        return var2.field_6713 == this.field_6713;
    }
}

