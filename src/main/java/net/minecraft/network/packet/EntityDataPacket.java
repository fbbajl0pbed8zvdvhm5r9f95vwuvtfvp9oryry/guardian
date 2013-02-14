package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.data.SyncedData__Entry;
import net.minecraft.network.PacketHandler;

public class EntityDataPacket extends Packet {
    public int id;
    private List<SyncedData__Entry> dataEntries;

    public EntityDataPacket() {
    }

    public EntityDataPacket(int var1, SyncedData var2, boolean var3) {
        this.id = var1;
        if (var3) {
            this.dataEntries = var2.getAll();
        } else {
            this.dataEntries = var2.collectDirty();
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.dataEntries = SyncedData.readEntries(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        SyncedData.writeEntries(this.dataEntries, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityData(this);
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData__Entry> getDataEntries() {
        return this.dataEntries;
    }
}

