package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityDataS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private List<SyncedData.Entry<?>> dataEntries;

    public EntityDataS2CPacket() {
    }

    public EntityDataS2CPacket(int i, SyncedData syncedData, boolean bl) {
        this.id = i;
        if (bl) {
            this.dataEntries = syncedData.getAll();
            syncedData.markClean();
        } else {
            this.dataEntries = syncedData.collectDirty();
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.dataEntries = SyncedData.read(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        SyncedData.write(this.dataEntries, packetByteBuf);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityData(this);
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData.Entry<?>> getDataEntries() {
        return this.dataEntries;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

