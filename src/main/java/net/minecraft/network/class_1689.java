package net.minecraft.network;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;

public class class_1689 extends Packet {
    private float sideways;
    private float forward;
    private boolean jumping;
    private boolean sneaking;

    public class_1689() {
    }

    @Environment(EnvType.CLIENT)
    public class_1689(float var1, float var2, boolean var3, boolean var4) {
        this.sideways = var1;
        this.forward = var2;
        this.jumping = var3;
        this.sneaking = var4;
    }

    @Override
    public void read(DataInput var1) {
        this.sideways = var1.readFloat();
        this.forward = var1.readFloat();
        this.jumping = var1.readBoolean();
        this.sneaking = var1.readBoolean();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeFloat(this.sideways);
        var1.writeFloat(this.forward);
        var1.writeBoolean(this.jumping);
        var1.writeBoolean(this.sneaking);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerInput(this);
    }

    @Override
    public int getSize() {
        return 10;
    }

    public float getSideways() {
        return this.sideways;
    }

    public float getForward() {
        return this.forward;
    }

    public boolean isJumping() {
        return this.jumping;
    }

    public boolean isSneaking() {
        return this.sneaking;
    }
}

