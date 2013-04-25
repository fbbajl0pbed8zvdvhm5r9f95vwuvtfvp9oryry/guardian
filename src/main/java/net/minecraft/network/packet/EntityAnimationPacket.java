package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class EntityAnimationPacket extends Packet {
    public int id;
    public int action;

    public EntityAnimationPacket() {
    }

    public EntityAnimationPacket(Entity var1, int var2) {
        this.id = var1.networkId;
        this.action = var2;
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityAnimation(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

