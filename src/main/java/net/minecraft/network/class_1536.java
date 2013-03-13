package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;

public class class_1536 extends Packet {
    private String particle;
    private float x;
    private float y;
    private float z;
    private float offsetX;
    private float offsetY;
    private float offsetZ;
    private float speed;
    private int count;

    @Override
    public void readFrom(DataInputStream var1) {
        this.particle = getString(var1, 64);
        this.x = var1.readFloat();
        this.y = var1.readFloat();
        this.z = var1.readFloat();
        this.offsetX = var1.readFloat();
        this.offsetY = var1.readFloat();
        this.offsetZ = var1.readFloat();
        this.speed = var1.readFloat();
        this.count = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.particle, var1);
        var1.writeFloat(this.x);
        var1.writeFloat(this.y);
        var1.writeFloat(this.z);
        var1.writeFloat(this.offsetX);
        var1.writeFloat(this.offsetY);
        var1.writeFloat(this.offsetZ);
        var1.writeFloat(this.speed);
        var1.writeInt(this.count);
    }

    @Environment(EnvType.CLIENT)
    public String getParticle() {
        return this.particle;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public float getOffsetX() {
        return this.offsetX;
    }

    @Environment(EnvType.CLIENT)
    public float getOffsetY() {
        return this.offsetY;
    }

    @Environment(EnvType.CLIENT)
    public float getOffsetZ() {
        return this.offsetZ;
    }

    @Environment(EnvType.CLIENT)
    public float getSpeed() {
        return this.speed;
    }

    @Environment(EnvType.CLIENT)
    public int getCount() {
        return this.count;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onParticle(this);
    }

    @Override
    public int getSize() {
        return 64;
    }
}

