package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;

public class ScoreboardScoreS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String owner = "";
    private String objective = "";
    private int score;
    private ScoreboardScoreS2CPacket.UpdateMode updateMode;

    public ScoreboardScoreS2CPacket() {
    }

    public ScoreboardScoreS2CPacket(ScoreboardScore scoreboardScore) {
        this.owner = scoreboardScore.getOwner();
        this.objective = scoreboardScore.getObjective().getName();
        this.score = scoreboardScore.get();
        this.updateMode = ScoreboardScoreS2CPacket.UpdateMode.CHANGE;
    }

    public ScoreboardScoreS2CPacket(String string) {
        this.owner = string;
        this.objective = "";
        this.score = 0;
        this.updateMode = ScoreboardScoreS2CPacket.UpdateMode.REMOVE;
    }

    public ScoreboardScoreS2CPacket(String string, ScoreboardObjective scoreboardObjective) {
        this.owner = string;
        this.objective = scoreboardObjective.getName();
        this.score = 0;
        this.updateMode = ScoreboardScoreS2CPacket.UpdateMode.REMOVE;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.owner = packetByteBuf.readString(40);
        this.updateMode = packetByteBuf.readEnum(ScoreboardScoreS2CPacket.UpdateMode.class);
        this.objective = packetByteBuf.readString(16);
        if (this.updateMode != ScoreboardScoreS2CPacket.UpdateMode.REMOVE) {
            this.score = packetByteBuf.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.owner);
        packetByteBuf.writeEnum(this.updateMode);
        packetByteBuf.writeString(this.objective);
        if (this.updateMode != ScoreboardScoreS2CPacket.UpdateMode.REMOVE) {
            packetByteBuf.writeVarInt(this.score);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleScoreboardScore(this);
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
    public ScoreboardScoreS2CPacket.UpdateMode getUpdateMode() {
        return this.updateMode;
    }

    public enum UpdateMode {
        CHANGE,
        REMOVE;
    }
}

