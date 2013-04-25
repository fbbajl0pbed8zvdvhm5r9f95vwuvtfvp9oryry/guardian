package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class DisconnectPacket extends Packet {
    public String reason;

    public DisconnectPacket() {
    }

    public DisconnectPacket(String var1) {
        this.reason = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.reason = readString(var1, 256);
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.reason, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleDisconnect(this);
    }

    @Override
    public int getSize() {
        return this.reason.length();
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

