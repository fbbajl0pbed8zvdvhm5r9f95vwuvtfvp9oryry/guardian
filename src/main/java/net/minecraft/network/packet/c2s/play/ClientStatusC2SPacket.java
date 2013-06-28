package net.minecraft.network.packet.c2s.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ClientStatusC2SPacket extends Packet {
    public int mode;

    public ClientStatusC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientStatusC2SPacket(int var1) {
        this.mode = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.mode = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(this.mode & 0xFF);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onClientStatus(this);
    }

    @Override
    public int getSize() {
        return 1;
    }
}

