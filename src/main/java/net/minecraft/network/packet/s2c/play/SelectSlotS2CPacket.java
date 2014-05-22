package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class SelectSlotS2CPacket implements Packet {
    private int slot;

    public SelectSlotS2CPacket() {
    }

    public SelectSlotS2CPacket(int var1) {
        this.slot = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.slot);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSelectSlot(this);
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }
}

