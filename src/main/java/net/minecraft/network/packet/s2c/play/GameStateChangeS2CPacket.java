package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class GameStateChangeS2CPacket extends Packet {
    public static final String[] REASON_MESSAGES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    public int changeType;
    public int field_2474;

    public GameStateChangeS2CPacket() {
    }

    public GameStateChangeS2CPacket(int var1, int var2) {
        this.changeType = var1;
        this.field_2474 = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.changeType = var1.readByte();
        this.field_2474 = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.changeType);
        var1.writeByte(this.field_2474);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onGameStateChange(this);
    }

    @Override
    public int getSize() {
        return 2;
    }
}

