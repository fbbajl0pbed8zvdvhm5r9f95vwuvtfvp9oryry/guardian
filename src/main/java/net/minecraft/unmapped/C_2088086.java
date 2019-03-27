package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class C_2088086 implements Packet<ClientPlayPacketHandler> {
    private int f_5302482;

    public C_2088086() {
    }

    public C_2088086(int i) {
        this.f_5302482 = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_5302482 = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_5302482);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_2606165(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_4532275() {
        return this.f_5302482;
    }
}

