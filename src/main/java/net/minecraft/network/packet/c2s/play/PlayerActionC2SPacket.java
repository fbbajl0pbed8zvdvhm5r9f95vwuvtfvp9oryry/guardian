package net.minecraft.network.packet.c2s.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerActionC2SPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int side;
    public int action;

    public PlayerActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerActionC2SPacket(int var1, int var2, int var3, int var4, int var5) {
        this.action = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.side = var5;
    }

    @Override
    public void read(DataInput var1) {
        this.action = var1.readUnsignedByte();
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.side = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.write(this.action);
        var1.writeInt(this.x);
        var1.write(this.y);
        var1.writeInt(this.z);
        var1.write(this.side);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerAction(this);
    }

    @Override
    public int getSize() {
        return 11;
    }
}

