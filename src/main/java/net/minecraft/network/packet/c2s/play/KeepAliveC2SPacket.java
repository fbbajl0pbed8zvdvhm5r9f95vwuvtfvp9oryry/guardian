package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class KeepAliveC2SPacket extends Packet {
    private int time;

    public KeepAliveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public KeepAliveC2SPacket(int var1) {
        this.time = var1;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.time = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.time);
    }

    @Override
    public boolean method_7533() {
        return true;
    }

    public int getTime() {
        return this.time;
    }
}

