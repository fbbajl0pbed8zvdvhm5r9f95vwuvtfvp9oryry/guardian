package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2584;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.util.PacketByteBuf;

public class ScoreboardPlayerUpdateS2CPacket implements Packet {
    private String playerName = "";
    private String objectiveName = "";
    private int score;
    private class_2584 field_11673;

    public ScoreboardPlayerUpdateS2CPacket() {
    }

    public ScoreboardPlayerUpdateS2CPacket(ScoreboardPlayerScore var1) {
        this.playerName = var1.getPlayerName();
        this.objectiveName = var1.getObjective().getName();
        this.score = var1.getScore();
        this.field_11673 = class_2584.CHANGE;
    }

    public ScoreboardPlayerUpdateS2CPacket(String var1) {
        this.playerName = var1;
        this.objectiveName = "";
        this.score = 0;
        this.field_11673 = class_2584.REMOVE;
    }

    public ScoreboardPlayerUpdateS2CPacket(String var1, ScoreboardObjective var2) {
        this.playerName = var1;
        this.objectiveName = var2.getName();
        this.score = 0;
        this.field_11673 = class_2584.REMOVE;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.playerName = var1.readString(40);
        this.field_11673 = (class_2584)var1.readEnumConstant(class_2584.class);
        this.objectiveName = var1.readString(16);
        if (this.field_11673 != class_2584.REMOVE) {
            this.score = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.playerName);
        var1.writeEnum(this.field_11673);
        var1.writeString(this.objectiveName);
        if (this.field_11673 != class_2584.REMOVE) {
            var1.writeVarInt(this.score);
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
    public class_2584 method_7897() {
        return this.field_11673;
    }
}

