package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class PingHostPacket extends Packet {
    public int ping = 0;

    @Override
    public void read(DataInput var1) {
        try {
            this.ping = var1.readByte();
        } catch (Throwable var3) {
            this.ping = 0;
        }
    }

    @Override
    public void write(DataOutput var1) {
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePingHost(this);
    }

    @Override
    public int getSize() {
        return 0;
    }
}

