package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityTrackerUpdateS2CPacket extends Packet {
    public int id;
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
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.trackedValues = DataTracker.method_2695(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        DataTracker.method_2699(this.trackedValues, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityTrackerUpdate(this);
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    public List getTrackedValues() {
        return this.trackedValues;
    }
}

