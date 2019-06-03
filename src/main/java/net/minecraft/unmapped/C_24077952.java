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
    private int f_10859103;
    private int f_89271531;
    private boolean f_60493121;
    private boolean f_83408739;

    public C_24077952() {
    }

    public C_24077952(int i, TradeOffers tradeOffers, int j, int k, boolean bl, boolean bl2) {
        this.f_20294831 = i;
        this.f_89239473 = tradeOffers;
        this.f_10859103 = j;
        this.f_89271531 = k;
        this.f_60493121 = bl;
        this.f_83408739 = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_20294831 = packetByteBuf.readVarInt();
        this.f_89239473 = TradeOffers.deserialize(packetByteBuf);
        this.f_10859103 = packetByteBuf.readVarInt();
        this.f_89271531 = packetByteBuf.readVarInt();
        this.f_60493121 = packetByteBuf.readBoolean();
        this.f_83408739 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_20294831);
        this.f_89239473.serialize(packetByteBuf);
        packetByteBuf.writeVarInt(this.f_10859103);
        packetByteBuf.writeVarInt(this.f_89271531);
        packetByteBuf.writeBoolean(this.f_60493121);
        packetByteBuf.writeBoolean(this.f_83408739);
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

    @Environment(EnvType.CLIENT)
    public int m_52271318() {
        return this.f_10859103;
    }

    @Environment(EnvType.CLIENT)
    public int m_76995605() {
        return this.f_89271531;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_36122627() {
        return this.f_60493121;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_17123263() {
        return this.f_83408739;
    }
}

