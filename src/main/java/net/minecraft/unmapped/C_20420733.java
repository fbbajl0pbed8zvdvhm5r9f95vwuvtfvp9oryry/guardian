package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class C_20420733 implements Packet<ClientPlayPacketHandler> {
    private int f_56063566;
    private int f_32598306;

    public C_20420733() {
    }

    public C_20420733(int i, int j) {
        this.f_56063566 = i;
        this.f_32598306 = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_56063566 = packetByteBuf.readVarInt();
        this.f_32598306 = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_56063566);
        packetByteBuf.writeVarInt(this.f_32598306);
    }

    public void m_45200922(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_15764923(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_95993948() {
        return this.f_56063566;
    }

    @Environment(EnvType.CLIENT)
    public int m_78957646() {
        return this.f_32598306;
    }
}

