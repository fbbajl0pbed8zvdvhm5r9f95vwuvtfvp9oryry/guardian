package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityTrackerUpdateS2CPacket implements Packet {
    private int id;
    private List trackedValues;

    public EntityTrackerUpdateS2CPacket() {
    }

    public EntityTrackerUpdateS2CPacket(int var1, DataTracker var2, boolean var3) {
        this.id = var1;
        if (var3) {
            this.trackedValues = var2.getEntries();
        } else {
            this.trackedValues = var2.getChangedEntries();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.trackedValues = DataTracker.deserializePacket(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        DataTracker.writeData(this.trackedValues, var1);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityTrackerUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public List getTrackedValues() {
        return this.trackedValues;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

