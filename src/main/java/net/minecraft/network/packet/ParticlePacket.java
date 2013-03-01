package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class ParticlePacket extends Packet {
    private String type;
    private float x;
    private float y;
    private float z;
    private float velocityX;
    private float velocityY;
    private float velocityZ;
    private float velocityScale;
    private int count;

    @Override
    public void read(DataInputStream var1) {
        this.type = readString(var1, 64);
        this.x = var1.readFloat();
        this.y = var1.readFloat();
        this.z = var1.readFloat();
        this.velocityX = var1.readFloat();
        this.velocityY = var1.readFloat();
        this.velocityZ = var1.readFloat();
        this.velocityScale = var1.readFloat();
        this.count = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.type, var1);
        var1.writeFloat(this.x);
        var1.writeFloat(this.y);
        var1.writeFloat(this.z);
        var1.writeFloat(this.velocityX);
        var1.writeFloat(this.velocityY);
        var1.writeFloat(this.velocityZ);
        var1.writeFloat(this.velocityScale);
        var1.writeInt(this.count);
    }

    @Environment(EnvType.CLIENT)
    public String getType() {
        return this.type;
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
    public float getVelocityX() {
        return this.velocityX;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityY() {
        return this.velocityY;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityZ() {
        return this.velocityZ;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityScale() {
        return this.velocityScale;
    }

    @Environment(EnvType.CLIENT)
    public int getCount() {
        return this.count;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleParticle(this);
    }

    @Override
    public int getSize() {
        return 64;
    }
}

