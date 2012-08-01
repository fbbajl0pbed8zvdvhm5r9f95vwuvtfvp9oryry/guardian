package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class PlayerPositionC2SPacket extends PlayerMoveC2SPacket {
    public PlayerPositionC2SPacket() {
        this.changePosition = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerPositionC2SPacket(double var1, double var3, double var5, double var7, boolean var9) {
        this.x = var1;
        this.collisionY = var3;
        this.y = var5;
        this.z = var7;
        this.onGround = var9;
        this.changePosition = true;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readDouble();
        this.collisionY = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        super.readFrom(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.collisionY);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        super.writeTo(var1);
    }

    @Override
    public int getSize() {
        return 33;
    }
}

