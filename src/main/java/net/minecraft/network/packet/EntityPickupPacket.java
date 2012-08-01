package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class EntityPickupPacket extends Packet {
    public int id;
    public int collectorId;

    public EntityPickupPacket() {
    }

    public EntityPickupPacket(int var1, int var2) {
        this.id = var1;
        this.collectorId = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.collectorId = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.collectorId);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityPickup(this);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

