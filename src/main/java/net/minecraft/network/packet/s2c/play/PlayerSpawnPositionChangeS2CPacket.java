package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerSpawnPositionChangeS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;

    public PlayerSpawnPositionChangeS2CPacket() {
    }

    public PlayerSpawnPositionChangeS2CPacket(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerSpawnPosition(this);
    }

    @Override
    public int getSize() {
        return 12;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }

    @Override
    public boolean canApplyAsync() {
        return false;
    }
}

