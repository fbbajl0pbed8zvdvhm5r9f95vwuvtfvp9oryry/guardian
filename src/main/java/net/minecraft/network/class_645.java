package net.minecraft.network;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.entity.Entity;
import net.minecraft.network.listener.PacketListener;

public class class_645 extends Packet {
    public int id;
    public int animationId;

    public class_645() {
    }

    public class_645(Entity var1, int var2) {
        this.id = var1.id;
        this.animationId = var2;
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.animationId = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.animationId);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityAnimation(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

