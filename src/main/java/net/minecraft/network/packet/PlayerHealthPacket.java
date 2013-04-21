package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class PlayerHealthPacket extends Packet {
    public float health;
    public int hunger;
    public float saturation;

    public PlayerHealthPacket() {
    }

    public PlayerHealthPacket(float var1, int var2, float var3) {
        this.health = var1;
        this.hunger = var2;
        this.saturation = var3;
    }

    @Override
    public void read(DataInput var1) {
        this.health = var1.readFloat();
        this.hunger = var1.readShort();
        this.saturation = var1.readFloat();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeFloat(this.health);
        var1.writeShort(this.hunger);
        var1.writeFloat(this.saturation);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerHealth(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

