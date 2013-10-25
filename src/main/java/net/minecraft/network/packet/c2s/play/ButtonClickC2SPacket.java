package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ButtonClickC2SPacket extends Packet {
    private int syncId;
    private int buttonId;

    public ButtonClickC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ButtonClickC2SPacket(int var1, int var2) {
        this.syncId = var1;
        this.buttonId = var2;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onButtonClick(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.syncId = var1.readByte();
        this.buttonId = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.syncId);
        var1.writeByte(this.buttonId);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, button=%d", this.syncId, this.buttonId);
    }

    public int getSyncId() {
        return this.syncId;
    }

    public int getButtonId() {
        return this.buttonId;
    }
}

