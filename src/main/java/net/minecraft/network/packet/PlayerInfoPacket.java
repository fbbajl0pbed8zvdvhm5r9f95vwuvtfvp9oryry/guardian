package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class PlayerInfoPacket extends Packet {
    public String playerName;
    public boolean online;
    public int ping;

    public PlayerInfoPacket() {
    }

    public PlayerInfoPacket(String var1, boolean var2, int var3) {
        this.playerName = var1;
        this.online = var2;
        this.ping = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.playerName = readString(var1, 16);
        this.online = var1.readByte() != 0;
        this.ping = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.playerName, var1);
        var1.writeByte(this.online ? 1 : 0);
        var1.writeShort(this.ping);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerInfo(this);
    }

    @Override
    public int getSize() {
        return this.playerName.length() + 2 + 1 + 2;
    }
}

