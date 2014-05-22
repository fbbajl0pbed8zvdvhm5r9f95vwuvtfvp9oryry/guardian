package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class SelectSlotC2SPacket implements Packet {
    private int slot;

    public SelectSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SelectSlotC2SPacket(int var1) {
        this.slot = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.slot);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleSelectSlot(this);
    }

    public int getSlot() {
        return this.slot;
    }
}

