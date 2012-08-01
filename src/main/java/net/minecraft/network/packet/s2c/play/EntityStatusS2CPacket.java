package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityStatusS2CPacket extends Packet {
    public int id;
    public byte status;

    public EntityStatusS2CPacket() {
    }

    public EntityStatusS2CPacket(int var1, byte var2) {
        this.id = var1;
        this.status = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.status = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.status);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityStatus(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

