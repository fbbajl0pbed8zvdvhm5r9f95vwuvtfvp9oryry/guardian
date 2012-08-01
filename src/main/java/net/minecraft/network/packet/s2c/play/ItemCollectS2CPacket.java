package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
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
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.collectorEntityId = var1.readInt();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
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

