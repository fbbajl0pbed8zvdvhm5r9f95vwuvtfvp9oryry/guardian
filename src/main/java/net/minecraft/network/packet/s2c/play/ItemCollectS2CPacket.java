package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ItemCollectS2CPacket extends Packet {
    public int entityId;
    public int collectorEntityId;

    public ItemCollectS2CPacket() {
    }

    public ItemCollectS2CPacket(int var1, int var2) {
        this.entityId = var1;
        this.collectorEntityId = var2;
    }

    @Override
    public void read(DataInput var1) {
        this.entityId = var1.readInt();
        this.collectorEntityId = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.entityId);
        var1.writeInt(this.collectorEntityId);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onItemPickupAnimation(this);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

