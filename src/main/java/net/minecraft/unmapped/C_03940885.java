package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class C_03940885 implements Packet<ClientPlayPacketHandler> {
    private int f_04994066;

    public C_03940885() {
    }

    public C_03940885(int i) {
        this.f_04994066 = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_04994066 = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_04994066);
    }

    public void m_49738117(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_01069069(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_87144614() {
        return this.f_04994066;
    }
}

