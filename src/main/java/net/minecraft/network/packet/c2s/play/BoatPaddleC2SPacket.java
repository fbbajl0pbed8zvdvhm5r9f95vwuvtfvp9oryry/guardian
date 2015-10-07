package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class BoatPaddleC2SPacket implements Packet<ServerPlayPacketHandler> {
    private float left;
    private float right;

    public BoatPaddleC2SPacket() {
    }

    public BoatPaddleC2SPacket(float f, float g) {
        this.left = f;
        this.right = g;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.left = packetByteBuf.readFloat();
        this.right = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeFloat(this.left);
        packetByteBuf.writeFloat(this.right);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleBoatPaddle(this);
    }

    public float getLeft() {
        return this.left;
    }

    public float getRight() {
        return this.right;
    }
}

