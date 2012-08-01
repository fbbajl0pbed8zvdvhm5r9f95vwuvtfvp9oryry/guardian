package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class RideEntityPacket extends Packet {
    public int id;
    public int mountId;

    public RideEntityPacket() {
    }

    public RideEntityPacket(Entity var1, Entity var2) {
        this.id = var1.networkId;
        this.mountId = var2 != null ? var2.networkId : -1;
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.mountId = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.mountId);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleRideEntity(this);
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        RideEntityPacket var2 = (RideEntityPacket)var1;
        return var2.id == this.id;
    }
}

