package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerInputC2SPacket implements Packet {
    private float sidewaysSpeed;
    private float forwardSpeed;
    private boolean jumping;
    private boolean sneaking;

    public PlayerInputC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInputC2SPacket(float var1, float var2, boolean var3, boolean var4) {
        this.sidewaysSpeed = var1;
        this.forwardSpeed = var2;
        this.jumping = var3;
        this.sneaking = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.sidewaysSpeed = var1.readFloat();
        this.forwardSpeed = var1.readFloat();
        byte var2 = var1.readByte();
        this.jumping = (var2 & 1) > 0;
        this.sneaking = (var2 & 2) > 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.sidewaysSpeed);
        var1.writeFloat(this.forwardSpeed);
        byte var2 = 0;
        if (this.jumping) {
            var2 = (byte)(var2 | 1);
        }

        if (this.sneaking) {
            var2 = (byte)(var2 | 2);
        }

        var1.writeByte(var2);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerInput(this);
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

