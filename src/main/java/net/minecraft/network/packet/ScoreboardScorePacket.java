package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;
import net.minecraft.scoreboard.ScoreboardScore;

public class ScoreboardScorePacket extends Packet {
    public String owner = "";
    public String objective = "";
    public int score = 0;
    public int updateMode = 0;

    public ScoreboardScorePacket() {
    }

    public ScoreboardScorePacket(ScoreboardScore var1, int var2) {
        this.owner = var1.getOwner();
        this.objective = var1.getObjective().getName();
        this.score = var1.get();
        this.updateMode = var2;
    }

    public ScoreboardScorePacket(String var1) {
        this.owner = var1;
        this.objective = "";
        this.score = 0;
        this.updateMode = 1;
    }

    @Override
    public void read(DataInput var1) {
        this.owner = readString(var1, 16);
        this.updateMode = var1.readByte();
        if (this.updateMode != 1) {
            this.objective = readString(var1, 16);
            this.score = var1.readInt();
        }
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.owner, var1);
        var1.writeByte(this.updateMode);
        if (this.updateMode != 1) {
            writeString(this.objective, var1);
            var1.writeInt(this.score);
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleScoreboardScore(this);
    }

    @Override
    public int getSize() {
        return 2 + (this.owner == null ? 0 : this.owner.length()) + 2 + (this.objective == null ? 0 : this.objective.length()) + 4 + 1;
    }
}

