package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class PlayerPositionLookC2SPacket extends PlayerMoveC2SPacket {
    public PlayerPositionLookC2SPacket() {
        this.changeLook = true;
        this.changePosition = true;
    }

    public PlayerPositionLookC2SPacket(double var1, double var3, double var5, double var7, float var9, float var10, boolean var11) {
        this.x = var1;
        this.collisionY = var3;
        this.y = var5;
        this.z = var7;
        this.yaw = var9;
        this.pitch = var10;
        this.onGround = var11;
        this.changeLook = true;
        this.changePosition = true;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readDouble();
        this.collisionY = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.readFrom(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.collisionY);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.writeTo(var1);
    }

    @Override
    public int getSize() {
        return 41;
    }
}

