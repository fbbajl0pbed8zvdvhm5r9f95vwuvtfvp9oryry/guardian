package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.scoreboard.ScoreboardPlayerScore;

public class ScoreboardPlayerUpdateS2CPacket extends Packet {
    public String field_6071 = "";
    public String field_6072 = "";
    public int field_6073;
    public int field_6074;

    public ScoreboardPlayerUpdateS2CPacket() {
    }

    public ScoreboardPlayerUpdateS2CPacket(ScoreboardPlayerScore var1, int var2) {
        this.field_6071 = var1.getPlayerName();
        this.field_6072 = var1.getObjective().getName();
        this.field_6073 = var1.getScore();
        this.field_6074 = var2;
    }

    public ScoreboardPlayerUpdateS2CPacket(String var1) {
        this.field_6071 = var1;
        this.field_6072 = "";
        this.field_6073 = 0;
        this.field_6074 = 1;
    }

    @Override
    public void read(DataInput var1) {
        this.field_6071 = readString(var1, 16);
        this.field_6074 = var1.readByte();
        if (this.field_6074 != 1) {
            this.field_6072 = readString(var1, 16);
            this.field_6073 = var1.readInt();
        }
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.field_6071, var1);
        var1.writeByte(this.field_6074);
        if (this.field_6074 != 1) {
            writeString(this.field_6072, var1);
            var1.writeInt(this.field_6073);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onScoreboardPlayerUpdate(this);
    }

    @Override
    public int getSize() {
        return 2 + (this.field_6071 == null ? 0 : this.field_6071.length()) + 2 + (this.field_6072 == null ? 0 : this.field_6072.length()) + 4 + 1;
    }
}

