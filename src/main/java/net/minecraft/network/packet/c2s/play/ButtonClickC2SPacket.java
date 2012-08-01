package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ButtonClickC2SPacket extends Packet {
    public int syncId;
    public int buttonId;

    public ButtonClickC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ButtonClickC2SPacket(int var1, int var2) {
        this.syncId = var1;
        this.buttonId = var2;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onButtonClick(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
        this.buttonId = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
        var1.writeByte(this.buttonId);
    }

    @Override
    public int getSize() {
        return 2;
    }
}

