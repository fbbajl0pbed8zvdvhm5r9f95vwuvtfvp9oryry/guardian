package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PacketByteBuf;

public class PlayerPositionLookC2SPacket extends PlayerMoveC2SPacket {
    public PlayerPositionLookC2SPacket() {
        this.changePosition = true;
        this.changeLook = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerPositionLookC2SPacket(double var1, double var3, double var5, double var7, float var9, float var10, boolean var11) {
        this.x = var1;
        this.y = var3;
        this.field_8799 = var5;
        this.z = var7;
        this.yaw = var9;
        this.pitch = var10;
        this.onGround = var11;
        this.changeLook = true;
        this.changePosition = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.y = var1.readDouble();
        this.field_8799 = var1.readDouble();
        this.z = var1.readDouble();
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.y);
        var1.writeDouble(this.field_8799);
        var1.writeDouble(this.z);
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.write(var1);
    }
}

