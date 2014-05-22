package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityDataS2CPacket implements Packet {
    private int id;
    private List dataEntries;

    public EntityDataS2CPacket() {
    }

    public EntityDataS2CPacket(int var1, SyncedData var2, boolean var3) {
        this.id = var1;
        if (var3) {
            this.dataEntries = var2.getAll();
        } else {
            this.dataEntries = var2.collectDirty();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.dataEntries = SyncedData.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        SyncedData.write(this.dataEntries, var1);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityData(this);
    }

    @Environment(EnvType.CLIENT)
    public List getDataEntries() {
        return this.dataEntries;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

