package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class KeepAliveC2SPacket extends Packet {
    private int timeMillis;

    public KeepAliveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public KeepAliveC2SPacket(int var1) {
        this.timeMillis = var1;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.timeMillis = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.timeMillis);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }

    public int getTimeMillis() {
        return this.timeMillis;
    }
}

