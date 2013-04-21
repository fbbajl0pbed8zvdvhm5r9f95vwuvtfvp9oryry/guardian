package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class PlayerHandActionPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int face;
    public int action;

    public PlayerHandActionPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionPacket(int var1, int var2, int var3, int var4, int var5) {
        this.action = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.face = var5;
    }

    @Override
    public void read(DataInput var1) {
        this.action = var1.readUnsignedByte();
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.face = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.write(this.action);
        var1.writeInt(this.x);
        var1.write(this.y);
        var1.writeInt(this.z);
        var1.write(this.face);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerHandAction(this);
    }

    @Override
    public int getSize() {
        return 11;
    }
}

