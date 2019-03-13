package net.minecraft.unmapped;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.Difficulty;

public class C_42092314 implements Packet<ServerPlayPacketHandler> {
    private Difficulty f_21307235;

    public C_42092314() {
    }

    public C_42092314(Difficulty difficulty) {
        this.f_21307235 = difficulty;
    }

    public void m_08311878(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_18154206(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_21307235 = Difficulty.byId(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.f_21307235.getId());
    }

    public Difficulty m_13497982() {
        return this.f_21307235;
    }
}

