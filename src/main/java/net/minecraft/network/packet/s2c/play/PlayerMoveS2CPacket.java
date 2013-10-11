package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerMoveS2CPacket extends Packet {
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private boolean onGround;

    public PlayerMoveS2CPacket() {
    }

    public PlayerMoveS2CPacket(double var1, double var3, double var5, float var7, float var8, boolean var9) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        this.yaw = var7;
        this.pitch = var8;
        this.onGround = var9;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        this.onGround = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        var1.writeBoolean(this.onGround);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerMove(this);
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
    public float getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public float getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOnGround() {
        return this.onGround;
    }
}

