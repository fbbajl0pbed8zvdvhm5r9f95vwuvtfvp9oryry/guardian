package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class SpawnPointPacket extends Packet {
    public int x;
    public int y;
    public int z;

    public SpawnPointPacket() {
    }

    public SpawnPointPacket(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleSpawnPoint(this);
    }

    @Override
    public int getSize() {
        return 12;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return false;
    }
}

