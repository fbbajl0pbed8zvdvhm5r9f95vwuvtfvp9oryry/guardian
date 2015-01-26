package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class WorldTimeS2CPacket implements Packet<ClientPlayPacketHandler> {
    private long time;
    private long timeOfDay;

    public WorldTimeS2CPacket() {
    }

    public WorldTimeS2CPacket(long l, long m, boolean bl) {
        this.time = l;
        this.timeOfDay = m;
        if (!bl) {
            this.timeOfDay = -this.timeOfDay;
            if (this.timeOfDay == 0L) {
                this.timeOfDay = -1L;
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.time = packetByteBuf.readLong();
        this.timeOfDay = packetByteBuf.readLong();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeLong(this.time);
        packetByteBuf.writeLong(this.timeOfDay);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldTime(this);
    }

    @Environment(EnvType.CLIENT)
    public long getTime() {
        return this.time;
    }

    @Environment(EnvType.CLIENT)
    public long getTimeOfDay() {
        return this.timeOfDay;
    }
}

