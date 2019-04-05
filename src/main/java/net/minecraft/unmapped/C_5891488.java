package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class C_5891488 implements Packet<ClientPlayPacketHandler> {
    private int f_3616363;
    private int f_2877518;

    public C_5891488() {
    }

    public C_5891488(int i, int j) {
        this.f_3616363 = i;
        this.f_2877518 = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_3616363 = packetByteBuf.readVarInt();
        this.f_2877518 = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_3616363);
        packetByteBuf.writeVarInt(this.f_2877518);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_3936708(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_5125323() {
        return this.f_3616363;
    }

    @Environment(EnvType.CLIENT)
    public int m_9441086() {
        return this.f_2877518;
    }
}

