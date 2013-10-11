package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class WorldTimeS2CPacket extends Packet {
    private long time;
    private long timeOfDay;

    public WorldTimeS2CPacket() {
    }

    public WorldTimeS2CPacket(long var1, long var3, boolean var5) {
        this.time = var1;
        this.timeOfDay = var3;
        if (!var5) {
            this.timeOfDay = -this.timeOfDay;
            if (this.timeOfDay == 0L) {
                this.timeOfDay = -1L;
            }
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.time = var1.readLong();
        this.timeOfDay = var1.readLong();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeLong(this.time);
        var1.writeLong(this.timeOfDay);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldTime(this);
    }

    @Override
    public String asString() {
        return String.format("time=%d,dtime=%d", this.time, this.timeOfDay);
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

