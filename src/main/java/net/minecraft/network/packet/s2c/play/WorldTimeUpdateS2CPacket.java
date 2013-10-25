package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class WorldTimeUpdateS2CPacket extends Packet {
    private long time;
    private long timeOfDay;

    public WorldTimeUpdateS2CPacket() {
    }

    public WorldTimeUpdateS2CPacket(long var1, long var3, boolean var5) {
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

    public void apply(ClientPlayPacketListener var1) {
        var1.onWorldTimeUpdate(this);
    }

    @Override
    public String dataToString() {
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

