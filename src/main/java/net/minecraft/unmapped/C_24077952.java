package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.village.trade.TradeOffers;

public class C_24077952 implements Packet<ClientPlayPacketHandler> {
    private int f_20294831;
    private TradeOffers f_89239473;

    public C_24077952() {
    }

    public C_24077952(int i, TradeOffers tradeOffers) {
        this.f_20294831 = i;
        this.f_89239473 = tradeOffers;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_20294831 = packetByteBuf.readVarInt();
        this.f_89239473 = TradeOffers.deserialize(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_20294831);
        this.f_89239473.serialize(packetByteBuf);
    }

    public void m_42105910(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_74021905(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_13064826() {
        return this.f_20294831;
    }

    @Environment(EnvType.CLIENT)
    public TradeOffers m_10364896() {
        return this.f_89239473;
    }
}

