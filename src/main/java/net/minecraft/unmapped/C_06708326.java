package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class C_06708326 implements Packet<ServerPlayPacketHandler> {
    private boolean f_60785129;

    public C_06708326() {
    }

    @Environment(EnvType.CLIENT)
    public C_06708326(boolean bl) {
        this.f_60785129 = bl;
    }

    public void m_33720988(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.m_20002956(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_60785129 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.f_60785129);
    }

    public boolean m_31334426() {
        return this.f_60785129;
    }
}

