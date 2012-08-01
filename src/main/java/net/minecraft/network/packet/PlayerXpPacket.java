package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class PlayerXpPacket extends Packet {
    public float levelProgress;
    public int xp;
    public int level;

    public PlayerXpPacket() {
    }

    public PlayerXpPacket(float var1, int var2, int var3) {
        this.levelProgress = var1;
        this.xp = var2;
        this.level = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.levelProgress = var1.readFloat();
        this.level = var1.readShort();
        this.xp = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeFloat(this.levelProgress);
        var1.writeShort(this.level);
        var1.writeShort(this.xp);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerXp(this);
    }

    @Override
    public int getSize() {
        return 4;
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
        return true;
    }
}

