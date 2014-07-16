package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class ParticleS2CPacket implements Packet {
    private ParticleType type;
    private float x;
    private float y;
    private float z;
    private float velocityX;
    private float velocityY;
    private float velocityZ;
    private float velocityScale;
    private int count;
    private boolean ignoreDistance;
    private int[] parameters;

    public ParticleS2CPacket() {
    }

    public ParticleS2CPacket(
        ParticleType var1, boolean var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int... var11
    ) {
        this.type = var1;
        this.ignoreDistance = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.velocityX = var6;
        this.velocityY = var7;
        this.velocityZ = var8;
        this.velocityScale = var9;
        this.count = var10;
        this.parameters = var11;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.type = ParticleType.byId(var1.readInt());
        if (this.type == null) {
            this.type = ParticleType.BARRIER;
        }

        this.ignoreDistance = var1.readBoolean();
        this.x = var1.readFloat();
        this.y = var1.readFloat();
        this.z = var1.readFloat();
        this.velocityX = var1.readFloat();
        this.velocityY = var1.readFloat();
        this.velocityZ = var1.readFloat();
        this.velocityScale = var1.readFloat();
        this.count = var1.readInt();
        int var2 = this.type.getParameterCount();
        this.parameters = new int[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.parameters[var3] = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.type.getId());
        var1.writeBoolean(this.ignoreDistance);
        var1.writeFloat(this.x);
        var1.writeFloat(this.y);
        var1.writeFloat(this.z);
        var1.writeFloat(this.velocityX);
        var1.writeFloat(this.velocityY);
        var1.writeFloat(this.velocityZ);
        var1.writeFloat(this.velocityScale);
        var1.writeInt(this.count);
        int var2 = this.type.getParameterCount();

        for (int var3 = 0; var3 < var2; var3++) {
            var1.writeVarInt(this.parameters[var3]);
        }
    }

    @Environment(EnvType.CLIENT)
    public ParticleType getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public boolean getIgnoreDistance() {
        return this.ignoreDistance;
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

    @Environment(EnvType.CLIENT)
    public int[] getParameters() {
        return this.parameters;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleParticle(this);
    }
}

