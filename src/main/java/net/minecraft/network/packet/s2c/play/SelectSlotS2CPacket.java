package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class SelectSlotS2CPacket extends Packet {
    public int slot;

    public SelectSlotS2CPacket() {
    }

    public SelectSlotS2CPacket(int var1) {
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

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSelectSlot(this);
    }
}

