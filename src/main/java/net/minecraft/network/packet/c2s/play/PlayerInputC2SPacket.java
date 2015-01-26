package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerInputC2SPacket implements Packet<ServerPlayPacketHandler> {
    private float sidewaysSpeed;
    private float forwardSpeed;
    private boolean jumping;
    private boolean sneaking;

    public PlayerInputC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInputC2SPacket(float f, float g, boolean bl, boolean bl2) {
        this.sidewaysSpeed = f;
        this.forwardSpeed = g;
        this.jumping = bl;
        this.sneaking = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.sidewaysSpeed = packetByteBuf.readFloat();
        this.forwardSpeed = packetByteBuf.readFloat();
        byte b = packetByteBuf.readByte();
        this.jumping = (b & 1) > 0;
        this.sneaking = (b & 2) > 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeFloat(this.sidewaysSpeed);
        packetByteBuf.writeFloat(this.forwardSpeed);
        byte b = 0;
        if (this.jumping) {
            b = (byte)(b | 1);
        }

        if (this.sneaking) {
            b = (byte)(b | 2);
        }

        packetByteBuf.writeByte(b);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerInput(this);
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

