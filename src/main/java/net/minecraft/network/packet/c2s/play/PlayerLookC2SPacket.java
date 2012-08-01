package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class PlayerLookC2SPacket extends PlayerMoveC2SPacket {
    public PlayerLookC2SPacket() {
        this.changeLook = true;
    }

    @Environment(EnvType.CLIENT)
    public PlayerLookC2SPacket(float var1, float var2, boolean var3) {
        this.yaw = var1;
        this.pitch = var2;
        this.onGround = var3;
        this.changeLook = true;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.readFrom(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.writeTo(var1);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

