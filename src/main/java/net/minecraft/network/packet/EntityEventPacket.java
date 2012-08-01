package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class EntityEventPacket extends Packet {
    public int id;
    public byte event;

    public EntityEventPacket() {
    }

    public EntityEventPacket(int var1, byte var2) {
        this.id = var1;
        this.event = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.event = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.event);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityEvent(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

