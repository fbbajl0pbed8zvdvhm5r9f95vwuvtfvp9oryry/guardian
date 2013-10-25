package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.util.PacketByteBuf;

public class ScoreboardPlayerUpdateS2CPacket extends Packet {
    private String playerName = "";
    private String objectiveName = "";
    private int score;
    private int field_8737;

    public ScoreboardPlayerUpdateS2CPacket() {
    }

    public ScoreboardPlayerUpdateS2CPacket(ScoreboardPlayerScore var1, int var2) {
        this.playerName = var1.getPlayerName();
        this.objectiveName = var1.getObjective().getName();
        this.score = var1.getScore();
        this.field_8737 = var2;
    }

    public ScoreboardPlayerUpdateS2CPacket(String var1) {
        this.playerName = var1;
        this.objectiveName = "";
        this.score = 0;
        this.field_8737 = 1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.playerName = var1.readString(16);
        this.field_8737 = var1.readByte();
        if (this.field_8737 != 1) {
            this.objectiveName = var1.readString(16);
            this.score = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.playerName);
        var1.writeByte(this.field_8737);
        if (this.field_8737 != 1) {
            var1.method_7423(this.objectiveName);
            var1.writeInt(this.score);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onScoreboardPlayerUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public String getPlayerName() {
        return this.playerName;
    }

    @Environment(EnvType.CLIENT)
    public String getObjectiveName() {
        return this.objectiveName;
    }

    @Environment(EnvType.CLIENT)
    public int getScore() {
        return this.score;
    }

    @Environment(EnvType.CLIENT)
    public int method_7897() {
        return this.field_8737;
    }
}

