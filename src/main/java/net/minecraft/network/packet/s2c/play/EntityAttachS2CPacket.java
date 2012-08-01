package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityAttachS2CPacket extends Packet {
    public int field_2631;
    public int field_2632;

    public EntityAttachS2CPacket() {
    }

    public EntityAttachS2CPacket(Entity var1, Entity var2) {
        this.field_2631 = var1.id;
        this.field_2632 = var2 != null ? var2.id : -1;
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2631 = var1.readInt();
        this.field_2632 = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.field_2631);
        var1.writeInt(this.field_2632);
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
        return var2.field_2631 == this.field_2631;
    }
}

