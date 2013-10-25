package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ParticleS2CPacket extends Packet {
    private String field_8657;
    private float x;
    private float y;
    private float z;
    private float offsetX;
    private float offsetY;
    private float offsetZ;
    private float speed;
    private int count;

    public ParticleS2CPacket() {
    }

    public ParticleS2CPacket(String var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        this.field_8657 = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.offsetX = var5;
        this.offsetY = var6;
        this.offsetZ = var7;
        this.speed = var8;
        this.count = var9;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8657 = var1.readString(64);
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
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.field_8657);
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
    public String method_7779() {
        return this.field_8657;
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

    public void apply(ClientPlayPacketListener var1) {
        var1.onParticle(this);
    }
}

