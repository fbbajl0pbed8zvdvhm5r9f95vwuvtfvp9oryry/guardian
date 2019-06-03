package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.village.trade.TradeOffers;

public class C_3905218 implements Packet<ClientPlayPacketHandler> {
    private int f_0005685;
    private TradeOffers f_2162154;
    private int f_0442716;
    private int f_0714379;
    private boolean f_8755417;
    private boolean f_3449888;

    public C_3905218() {
    }

    public C_3905218(int i, TradeOffers tradeOffers, int j, int k, boolean bl, boolean bl2) {
        this.f_0005685 = i;
        this.f_2162154 = tradeOffers;
        this.f_0442716 = j;
        this.f_0714379 = k;
        this.f_8755417 = bl;
        this.f_3449888 = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_0005685 = packetByteBuf.readVarInt();
        this.f_2162154 = TradeOffers.deserialize(packetByteBuf);
        this.f_0442716 = packetByteBuf.readVarInt();
        this.f_0714379 = packetByteBuf.readVarInt();
        this.f_8755417 = packetByteBuf.readBoolean();
        this.f_3449888 = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_0005685);
        this.f_2162154.serialize(packetByteBuf);
        packetByteBuf.writeVarInt(this.f_0442716);
        packetByteBuf.writeVarInt(this.f_0714379);
        packetByteBuf.writeBoolean(this.f_8755417);
        packetByteBuf.writeBoolean(this.f_3449888);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_1625406(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_1736058() {
        return this.f_0005685;
    }

    @Environment(EnvType.CLIENT)
    public TradeOffers m_8875925() {
        return this.f_2162154;
    }

    @Environment(EnvType.CLIENT)
    public int m_7392492() {
        return this.f_0442716;
    }

    @Environment(EnvType.CLIENT)
    public int m_4532018() {
        return this.f_0714379;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_0353444() {
        return this.f_8755417;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_7139221() {
        return this.f_3449888;
    }
}

