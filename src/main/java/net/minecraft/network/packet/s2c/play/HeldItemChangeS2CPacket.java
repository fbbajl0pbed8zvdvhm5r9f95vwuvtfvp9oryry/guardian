package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class HeldItemChangeS2CPacket implements Packet {
    private int slot;

    public HeldItemChangeS2CPacket() {
    }

    public HeldItemChangeS2CPacket(int var1) {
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

    public void apply(ClientPlayPacketListener var1) {
        var1.onHeldItemChange(this);
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }
}

