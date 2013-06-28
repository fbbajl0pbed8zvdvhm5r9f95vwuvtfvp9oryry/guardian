package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class HealthUpdateS2CPacket extends Packet {
    public float health;
    public int food;
    public float saturation;

    public HealthUpdateS2CPacket() {
    }

    public HealthUpdateS2CPacket(float var1, int var2, float var3) {
        this.health = var1;
        this.food = var2;
        this.saturation = var3;
    }

    @Override
    public void read(DataInput var1) {
        this.health = var1.readFloat();
        this.food = var1.readShort();
        this.saturation = var1.readFloat();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeFloat(this.health);
        var1.writeShort(this.food);
        var1.writeFloat(this.saturation);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onHealthUpdate(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

