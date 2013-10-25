package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PacketByteBuf;

public class PlayerPositionC2SPacket extends PlayerMoveC2SPacket {
    public PlayerPositionC2SPacket() {
        this.changePosition = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerPositionC2SPacket(double var1, double var3, double var5, double var7, boolean var9) {
        this.x = var1;
        this.y = var3;
        this.field_8799 = var5;
        this.z = var7;
        this.onGround = var9;
        this.changePosition = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.y = var1.readDouble();
        this.field_8799 = var1.readDouble();
        this.z = var1.readDouble();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.y);
        var1.writeDouble(this.field_8799);
        var1.writeDouble(this.z);
        super.write(var1);
    }
}

