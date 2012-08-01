package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class HealthUpdateS2CPacket extends Packet {
    public int hearts;
    public int food;
    public float saturation;

    public HealthUpdateS2CPacket() {
    }

    public HealthUpdateS2CPacket(int var1, int var2, float var3) {
        this.hearts = var1;
        this.food = var2;
        this.saturation = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.hearts = var1.readShort();
        this.food = var1.readShort();
        this.saturation = var1.readFloat();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeShort(this.hearts);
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

