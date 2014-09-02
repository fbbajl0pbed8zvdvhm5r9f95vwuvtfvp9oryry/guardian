package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class GuiCloseC2SPacket implements Packet {
    private int id;

    public GuiCloseC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public GuiCloseC2SPacket(int var1) {
        this.id = var1;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onGuiClose(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
    }
}

