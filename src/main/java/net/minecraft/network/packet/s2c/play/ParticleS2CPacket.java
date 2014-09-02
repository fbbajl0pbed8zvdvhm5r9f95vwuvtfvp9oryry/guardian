package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ParticleS2CPacket implements Packet {
    private ParticleType particleType;
    private float x;
    private float y;
    private float z;
    private float offsetX;
    private float offsetY;
    private float offsetZ;
    private float speed;
    private int count;
    private boolean longDistance;
    private int[] args;

    public ParticleS2CPacket() {
    }

    public ParticleS2CPacket(
        ParticleType var1, boolean var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int... var11
    ) {
        this.particleType = var1;
        this.longDistance = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.offsetX = var6;
        this.offsetY = var7;
        this.offsetZ = var8;
        this.speed = var9;
        this.count = var10;
        this.args = var11;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.particleType = ParticleType.getById(var1.readInt());
        if (this.particleType == null) {
            this.particleType = ParticleType.BARRIER;
        }

        this.longDistance = var1.readBoolean();
        this.x = var1.readFloat();
        this.y = var1.readFloat();
        this.z = var1.readFloat();
        this.offsetX = var1.readFloat();
        this.offsetY = var1.readFloat();
        this.offsetZ = var1.readFloat();
        this.speed = var1.readFloat();
        this.count = var1.readInt();
        int var2 = this.particleType.getArgs();
        this.args = new int[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.args[var3] = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.particleType.getId());
        var1.writeBoolean(this.longDistance);
        var1.writeFloat(this.x);
        var1.writeFloat(this.y);
        var1.writeFloat(this.z);
        var1.writeFloat(this.offsetX);
        var1.writeFloat(this.offsetY);
        var1.writeFloat(this.offsetZ);
        var1.writeFloat(this.speed);
        var1.writeInt(this.count);
        int var2 = this.particleType.getArgs();

        for (int var3 = 0; var3 < var2; var3++) {
            var1.writeVarInt(this.args[var3]);
        }
    }

    @Environment(EnvType.CLIENT)
    public ParticleType getParameters() {
        return this.particleType;
    }

    @Environment(EnvType.CLIENT)
    public boolean isLongDistance() {
        return this.longDistance;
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

    @Environment(EnvType.CLIENT)
    public int[] getArgs() {
        return this.args;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onParticle(this);
    }
}

