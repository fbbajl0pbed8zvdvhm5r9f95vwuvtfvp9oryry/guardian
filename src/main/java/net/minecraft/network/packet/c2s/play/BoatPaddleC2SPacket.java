package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class BoatPaddleC2SPacket implements Packet<ServerPlayPacketHandler> {
    private boolean left;
    private boolean right;

    public BoatPaddleC2SPacket() {
    }

    public BoatPaddleC2SPacket(boolean bl, boolean bl2) {
        this.left = bl;
        this.right = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.left = packetByteBuf.readBoolean();
        this.right = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.left);
        packetByteBuf.writeBoolean(this.right);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleBoatPaddle(this);
    }

    public boolean getLeft() {
        return this.left;
    }

    public boolean getRight() {
        return this.right;
    }
}

