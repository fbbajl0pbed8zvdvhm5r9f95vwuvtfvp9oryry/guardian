package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class AttachEntityPacket extends Packet {
    public int type;
    public int id;
    public int attachedId;

    public AttachEntityPacket() {
    }

    public AttachEntityPacket(int var1, Entity var2, Entity var3) {
        this.type = var1;
        this.id = var2.networkId;
        this.attachedId = var3 != null ? var3.networkId : -1;
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.attachedId = var1.readInt();
        this.type = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.attachedId);
        var1.writeByte(this.type);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAttachEntity(this);
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        AttachEntityPacket var2 = (AttachEntityPacket)var1;
        return var2.id == this.id;
    }
}

