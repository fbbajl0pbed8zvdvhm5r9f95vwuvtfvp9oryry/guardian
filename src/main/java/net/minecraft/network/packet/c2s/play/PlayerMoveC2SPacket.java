package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerMoveC2SPacket extends Packet {
    protected double x;
    protected double minY;
    protected double z;
    protected double y;
    protected float yaw;
    protected float pitch;
    protected boolean onGround;
    protected boolean hasPos;
    protected boolean hasAngles;

    public PlayerMoveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket(boolean var1) {
        this.onGround = var1;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerMove(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.onGround = var1.readUnsignedByte() != 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.onGround ? 1 : 0);
    }

    public double getX() {
        return this.x;
    }

    public double getMinY() {
        return this.minY;
    }

    public double getZ() {
        return this.z;
    }

    public double getY() {
        return this.y;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public boolean getOnGround() {
        return this.onGround;
    }

    public boolean hasPos() {
        return this.hasPos;
    }

    public boolean hasAngles() {
        return this.hasAngles;
    }

    public void setHasPos(boolean var1) {
        this.hasPos = var1;
    }
}

