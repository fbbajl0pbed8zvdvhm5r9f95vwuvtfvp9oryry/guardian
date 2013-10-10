package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;

public class PlayerMoveC2SPacket__Position extends PlayerMoveC2SPacket {
    public PlayerMoveC2SPacket__Position() {
        this.hasPos = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket__Position(double var1, double var3, double var5, double var7, boolean var9) {
        this.x = var1;
        this.minY = var3;
        this.y = var5;
        this.z = var7;
        this.onGround = var9;
        this.hasPos = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.minY = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.minY);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        super.write(var1);
    }
}

