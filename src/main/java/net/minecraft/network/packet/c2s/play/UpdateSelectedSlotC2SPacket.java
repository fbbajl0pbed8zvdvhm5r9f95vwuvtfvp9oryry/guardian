package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class UpdateSelectedSlotC2SPacket extends Packet {
    public int slot;

    public UpdateSelectedSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public UpdateSelectedSlotC2SPacket(int var1) {
        this.slot = var1;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.slot = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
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

