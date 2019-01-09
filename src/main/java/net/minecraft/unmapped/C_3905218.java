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

    public C_3905218() {
    }

    public C_3905218(int i, TradeOffers tradeOffers) {
        this.f_0005685 = i;
        this.f_2162154 = tradeOffers;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_0005685 = packetByteBuf.readVarInt();
        this.f_2162154 = TradeOffers.deserialize(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_0005685);
        this.f_2162154.serialize(packetByteBuf);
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
}

