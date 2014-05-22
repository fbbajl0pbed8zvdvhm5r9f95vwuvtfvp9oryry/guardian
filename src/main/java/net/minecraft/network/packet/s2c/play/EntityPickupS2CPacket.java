package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityPickupS2CPacket implements Packet {
    private int id;
    private int collectorId;

    public EntityPickupS2CPacket() {
    }

    public EntityPickupS2CPacket(int var1, int var2) {
        this.id = var1;
        this.collectorId = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.collectorId = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeVarInt(this.collectorId);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityPickup(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getCollectorId() {
        return this.collectorId;
    }
}

