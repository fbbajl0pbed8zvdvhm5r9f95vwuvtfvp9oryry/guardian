package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardScore;

public class ScoreboardScoreS2CPacket extends Packet {
    public String owner = "";
    public String objective = "";
    public int score;
    public int updateMode;

    public ScoreboardScoreS2CPacket() {
    }

    public ScoreboardScoreS2CPacket(ScoreboardScore var1, int var2) {
        this.owner = var1.getOwner();
        this.objective = var1.getObjective().getName();
        this.score = var1.get();
        this.updateMode = var2;
    }

    public ScoreboardScoreS2CPacket(String var1) {
        this.owner = var1;
        this.objective = "";
        this.score = 0;
        this.updateMode = 1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.owner = var1.readString(16);
        this.updateMode = var1.readByte();
        if (this.updateMode != 1) {
            this.objective = var1.readString(16);
            this.score = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.owner);
        var1.writeByte(this.updateMode);
        if (this.updateMode != 1) {
            var1.writeString(this.objective);
            var1.writeInt(this.score);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleScoreboardScore(this);
    }
}

