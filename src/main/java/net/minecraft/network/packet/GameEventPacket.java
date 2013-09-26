package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class GameEventPacket extends Packet {
    public static final String[] EVENT_MESSAGES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    public int event;
    public float data;

    public GameEventPacket() {
    }

    public GameEventPacket(int var1, float var2) {
        this.event = var1;
        this.data = var2;
    }

    @Override
    public void read(DataInput var1) {
        this.event = var1.readByte();
        this.data = var1.readFloat();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(this.event);
        var1.writeFloat(this.data);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleGameEvent(this);
    }

    @Override
    public int getSize() {
        return 2;
    }
}

