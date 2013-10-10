package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardObjectiveS2CPacket extends Packet {
    public String name;
    public String displayName;
    public int action;

    public ScoreboardObjectiveS2CPacket() {
    }

    public ScoreboardObjectiveS2CPacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.action = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(16);
        this.displayName = var1.readString(32);
        this.action = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeString(this.displayName);
        var1.writeByte(this.action);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleScoreboardObjective(this);
    }
}

