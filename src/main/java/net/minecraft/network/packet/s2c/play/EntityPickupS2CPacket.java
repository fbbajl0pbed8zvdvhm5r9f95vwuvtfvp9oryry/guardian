package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityPickupS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int collectorId;
    private int count;

    public EntityPickupS2CPacket() {
    }

    public EntityPickupS2CPacket(int i, int j, int k) {
        this.id = i;
        this.collectorId = j;
        this.count = k;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.collectorId = packetByteBuf.readVarInt();
        this.count = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeVarInt(this.collectorId);
        packetByteBuf.writeVarInt(this.count);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityPickup(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getCollectorId() {
        return this.collectorId;
    }

    @Environment(EnvType.CLIENT)
    public int getCount() {
        return this.count;
    }
}

