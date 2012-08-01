package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class PlayerMovePacket__Angles extends PlayerMovePacket {
    public PlayerMovePacket__Angles() {
        this.hasAngles = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovePacket__Angles(float var1, float var2, boolean var3) {
        this.yaw = var1;
        this.pitch = var2;
        this.onGround = var3;
        this.hasAngles = true;
    }

    @Override
    public void read(DataInputStream var1) {
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.read(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.write(var1);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

