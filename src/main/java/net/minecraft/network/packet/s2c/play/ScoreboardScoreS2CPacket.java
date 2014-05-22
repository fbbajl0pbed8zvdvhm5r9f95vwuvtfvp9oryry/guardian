package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;

public class ScoreboardScoreS2CPacket implements Packet {
    private String owner = "";
    private String objective = "";
    private int score;
    private ScoreboardScoreS2CPacket__UpdateMode updateMode;

    public ScoreboardScoreS2CPacket() {
    }

    public ScoreboardScoreS2CPacket(ScoreboardScore var1) {
        this.owner = var1.getOwner();
        this.objective = var1.getObjective().getName();
        this.score = var1.get();
        this.updateMode = ScoreboardScoreS2CPacket__UpdateMode.CHANGE;
    }

    public ScoreboardScoreS2CPacket(String var1) {
        this.owner = var1;
        this.objective = "";
        this.score = 0;
        this.updateMode = ScoreboardScoreS2CPacket__UpdateMode.REMOVE;
    }

    public ScoreboardScoreS2CPacket(String var1, ScoreboardObjective var2) {
        this.owner = var1;
        this.objective = var2.getName();
        this.score = 0;
        this.updateMode = ScoreboardScoreS2CPacket__UpdateMode.REMOVE;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.owner = var1.readString(40);
        this.updateMode = (ScoreboardScoreS2CPacket__UpdateMode)var1.readEnum(ScoreboardScoreS2CPacket__UpdateMode.class);
        if (this.updateMode != ScoreboardScoreS2CPacket__UpdateMode.REMOVE) {
            this.objective = var1.readString(16);
            this.score = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.owner);
        var1.writeEnum(this.updateMode);
        if (this.updateMode != ScoreboardScoreS2CPacket__UpdateMode.REMOVE) {
            var1.writeString(this.objective);
            var1.writeVarInt(this.score);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleScoreboardScore(this);
    }

    @Environment(EnvType.CLIENT)
    public String getOwner() {
        return this.owner;
    }

    @Environment(EnvType.CLIENT)
    public String getObjective() {
        return this.objective;
    }

    @Environment(EnvType.CLIENT)
    public int getScore() {
        return this.score;
    }

    @Environment(EnvType.CLIENT)
    public ScoreboardScoreS2CPacket__UpdateMode getUpdateMode() {
        return this.updateMode;
    }
}

