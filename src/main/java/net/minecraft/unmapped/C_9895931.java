package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class C_9895931 implements Packet<ServerPlayPacketHandler> {
    private boolean f_2671232;

    public C_9895931() {
    }

    @Environment(EnvType.CLIENT)
    public C_9895931(boolean bl) {
        this.f_2671232 = bl;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_0879988(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_2671232 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.f_2671232);
    }

    public boolean m_4993986() {
        return this.f_2671232;
    }
}

