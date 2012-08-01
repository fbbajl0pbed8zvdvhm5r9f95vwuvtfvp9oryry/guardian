package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class GameEventPacket extends Packet {
    public static final String[] EVENT_MESSAGES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    public int event;
    public int data;

    public GameEventPacket() {
    }

    public GameEventPacket(int var1, int var2) {
        this.event = var1;
        this.data = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.event = var1.readByte();
        this.data = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.event);
        var1.writeByte(this.data);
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

