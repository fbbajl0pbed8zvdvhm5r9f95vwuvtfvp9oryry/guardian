package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class PlayerInputPacket extends Packet {
    private float sidewaysSpeed;
    private float forwardSpeed;
    private boolean jumping;
    private boolean sneaking;

    public PlayerInputPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInputPacket(float var1, float var2, boolean var3, boolean var4) {
        this.sidewaysSpeed = var1;
        this.forwardSpeed = var2;
        this.jumping = var3;
        this.sneaking = var4;
    }

    @Override
    public void read(DataInput var1) {
        this.sidewaysSpeed = var1.readFloat();
        this.forwardSpeed = var1.readFloat();
        this.jumping = var1.readBoolean();
        this.sneaking = var1.readBoolean();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeFloat(this.sidewaysSpeed);
        var1.writeFloat(this.forwardSpeed);
        var1.writeBoolean(this.jumping);
        var1.writeBoolean(this.sneaking);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerInput(this);
    }

    @Override
    public int getSize() {
        return 10;
    }

    public float getSidewaysSpeed() {
        return this.sidewaysSpeed;
    }

    public float getForwardSpeed() {
        return this.forwardSpeed;
    }

    public boolean getJumping() {
        return this.jumping;
    }

    public boolean getSneaking() {
        return this.sneaking;
    }
}

