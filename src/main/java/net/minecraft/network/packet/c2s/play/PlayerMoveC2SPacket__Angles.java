package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;

public class PlayerMoveC2SPacket__Angles extends PlayerMoveC2SPacket {
    public PlayerMoveC2SPacket__Angles() {
        this.hasAngles = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket__Angles(float var1, float var2, boolean var3) {
        this.yaw = var1;
        this.pitch = var2;
        this.onGround = var3;
        this.hasAngles = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.write(var1);
    }
}

