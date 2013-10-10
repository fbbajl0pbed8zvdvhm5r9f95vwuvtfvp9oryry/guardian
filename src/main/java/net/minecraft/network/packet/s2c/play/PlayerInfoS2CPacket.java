package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerInfoS2CPacket extends Packet {
    public String playerName;
    public boolean online;
    public int ping;

    public PlayerInfoS2CPacket() {
    }

    public PlayerInfoS2CPacket(String var1, boolean var2, int var3) {
        this.playerName = var1;
        this.online = var2;
        this.ping = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.playerName = var1.readString(16);
        this.online = var1.readByte() != 0;
        this.ping = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.playerName);
        var1.writeByte(this.online ? 1 : 0);
        var1.writeShort(this.ping);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerInfo(this);
    }
}

