package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;

public class ClientboundSetPassengersPacket implements Packet<ClientGamePacketListener> {
    private int vehicle;
    private int[] passengers;

    public ClientboundSetPassengersPacket() {
    }

    public ClientboundSetPassengersPacket(Entity vehicle) {
        this.vehicle = vehicle.getId();
        List<Entity> list = vehicle.getPassengers();
        this.passengers = new int[list.size()];

        for (int i = 0; i < list.size(); i++) {
            this.passengers[i] = list.get(i).getId();
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.vehicle = friendlyByteBuf.readVarInt();
        this.passengers = friendlyByteBuf.readVarIntArray();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.vehicle);
        buffer.writeVarIntArray(this.passengers);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetEntityPassengersPacket(this);
    }

    @Environment(EnvType.CLIENT)
    public int[] getPassengers() {
        return this.passengers;
    }

    @Environment(EnvType.CLIENT)
    public int getVehicle() {
        return this.vehicle;
    }
}

