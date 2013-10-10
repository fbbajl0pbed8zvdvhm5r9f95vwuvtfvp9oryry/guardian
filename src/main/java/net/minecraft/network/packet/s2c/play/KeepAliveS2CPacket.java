package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class KeepAliveS2CPacket extends Packet {
    private int timeMillis;

    public KeepAliveS2CPacket() {
    }

    public KeepAliveS2CPacket(int var1) {
        this.timeMillis = var1;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.timeMillis = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.timeMillis);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public int getTimeMillis() {
        return this.timeMillis;
    }
}

