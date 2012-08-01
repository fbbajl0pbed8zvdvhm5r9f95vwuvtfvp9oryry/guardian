package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class PlayerMovePacket__Position extends PlayerMovePacket {
    public PlayerMovePacket__Position() {
        this.hasPos = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovePacket__Position(double var1, double var3, double var5, double var7, boolean var9) {
        this.x = var1;
        this.minY = var3;
        this.y = var5;
        this.z = var7;
        this.onGround = var9;
        this.hasPos = true;
    }

    @Override
    public void read(DataInputStream var1) {
        this.x = var1.readDouble();
        this.minY = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        super.read(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.minY);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        super.write(var1);
    }

    @Override
    public int getSize() {
        return 33;
    }
}

