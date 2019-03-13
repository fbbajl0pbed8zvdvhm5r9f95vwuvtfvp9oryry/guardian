package net.minecraft.unmapped;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.Difficulty;

public class C_7489071 implements Packet<ServerPlayPacketHandler> {
    private Difficulty f_2026333;

    public C_7489071() {
    }

    public C_7489071(Difficulty difficulty) {
        this.f_2026333 = difficulty;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_7884313(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_2026333 = Difficulty.byId(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.f_2026333.getId());
    }

    public Difficulty m_1962366() {
        return this.f_2026333;
    }
}

