package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class PlayerSleepPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int action;

    public PlayerSleepPacket() {
    }

    public PlayerSleepPacket(Entity var1, int var2, int var3, int var4, int var5) {
        this.action = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.id = var1.networkId;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readByte();
        this.z = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerSleep(this);
    }

    @Override
    public int getSize() {
        return 14;
    }
}

