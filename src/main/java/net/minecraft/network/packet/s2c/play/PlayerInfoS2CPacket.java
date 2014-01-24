package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerInfoS2CPacket extends Packet {
    private String playerName;
    private boolean online;
    private int ping;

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
        this.online = var1.readBoolean();
        this.ping = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.playerName);
        var1.writeBoolean(this.online);
        var1.writeVarInt(this.ping);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerInfo(this);
    }

    @Environment(EnvType.CLIENT)
    public String getPlayerName() {
        return this.playerName;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOnline() {
        return this.online;
    }

    @Environment(EnvType.CLIENT)
    public int getPing() {
        return this.ping;
    }
}

