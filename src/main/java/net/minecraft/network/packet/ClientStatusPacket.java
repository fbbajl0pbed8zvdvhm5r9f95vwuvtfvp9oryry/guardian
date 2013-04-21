package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class ClientStatusPacket extends Packet {
    public int status;

    public ClientStatusPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientStatusPacket(int var1) {
        this.status = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.status = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(this.status & 0xFF);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleClientStatus(this);
    }

    @Override
    public int getSize() {
        return 1;
    }
}

