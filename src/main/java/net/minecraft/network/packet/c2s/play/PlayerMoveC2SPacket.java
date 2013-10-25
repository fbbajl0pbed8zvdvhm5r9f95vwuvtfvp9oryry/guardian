package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerMoveC2SPacket extends Packet {
    protected double x;
    protected double y;
    protected double z;
    protected double field_8799;
    protected float yaw;
    protected float pitch;
    protected boolean onGround;
    protected boolean changePosition;
    protected boolean changeLook;

    public PlayerMoveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket(boolean var1) {
        this.onGround = var1;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerMove(this);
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

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public double method_7994() {
        return this.field_8799;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public boolean isPositionChanged() {
        return this.changePosition;
    }

    public boolean isLookChanged() {
        return this.changeLook;
    }

    public void setPositionChanged(boolean var1) {
        this.changePosition = var1;
    }
}

