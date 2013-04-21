package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class SelectSlotPacket extends Packet {
    public int slot;

    public SelectSlotPacket() {
    }

    public SelectSlotPacket(int var1) {
        this.slot = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.slot = var1.readShort();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeShort(this.slot);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleSelectSlot(this);
    }

    @Override
    public int getSize() {
        return 2;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

