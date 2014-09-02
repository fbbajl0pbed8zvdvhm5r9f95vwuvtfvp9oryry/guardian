package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class UpdateSelectedSlotC2SPacket implements Packet {
    private int selectedSlot;

    public UpdateSelectedSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public UpdateSelectedSlotC2SPacket(int var1) {
        this.selectedSlot = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.selectedSlot = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.selectedSlot);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onUpdateSelectedSlot(this);
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }
}

