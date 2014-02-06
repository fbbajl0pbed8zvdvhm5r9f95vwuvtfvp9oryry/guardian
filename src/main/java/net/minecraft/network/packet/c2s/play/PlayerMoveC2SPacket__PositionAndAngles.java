package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;

public class PlayerMoveC2SPacket__PositionAndAngles extends PlayerMoveC2SPacket {
    public PlayerMoveC2SPacket__PositionAndAngles() {
        this.hasPos = true;
        this.hasAngles = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket__PositionAndAngles(double var1, double var3, double var5, float var7, float var8, boolean var9) {
        this.x = var1;
        this.minY = var3;
        this.z = var5;
        this.yaw = var7;
        this.pitch = var8;
        this.onGround = var9;
        this.hasAngles = true;
        this.hasPos = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.minY = var1.readDouble();
        this.z = var1.readDouble();
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.minY);
        var1.writeDouble(this.z);
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.write(var1);
    }
}

