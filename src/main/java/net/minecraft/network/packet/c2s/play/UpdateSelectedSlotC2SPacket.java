package net.minecraft.network.packet.c2s.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class UpdateSelectedSlotC2SPacket extends Packet {
    public int slot;

    public UpdateSelectedSlotC2SPacket() {
    }

    public UpdateSelectedSlotC2SPacket(int var1) {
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
    public void apply(PacketListener var1) {
        var1.onUpdateSelectedSlot(this);
    }

    @Override
    public int getSize() {
        return 2;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

