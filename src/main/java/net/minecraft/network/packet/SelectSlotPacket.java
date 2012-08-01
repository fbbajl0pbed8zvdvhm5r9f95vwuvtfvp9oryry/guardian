package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class SelectSlotPacket extends Packet {
    public int slot;

    public SelectSlotPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SelectSlotPacket(int var1) {
        this.slot = var1;
    }

    @Override
    public void read(DataInputStream var1) {
        this.slot = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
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

