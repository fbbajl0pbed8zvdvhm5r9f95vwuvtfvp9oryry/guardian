package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityPassengersS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int[] passengerIds;

    public EntityPassengersS2CPacket() {
    }

    public EntityPassengersS2CPacket(Entity entity) {
        this.id = entity.getNetworkId();
        List<Entity> list = entity.getPassengers();
        this.passengerIds = new int[list.size()];

        for (int i = 0; i < list.size(); i++) {
            this.passengerIds[i] = list.get(i).getNetworkId();
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.passengerIds = packetByteBuf.readIntArray();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeIntArray(this.passengerIds);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityPassengers(this);
    }

    @Environment(EnvType.CLIENT)
    public int[] getPassengerIds() {
        return this.passengerIds;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

