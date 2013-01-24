package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardDisplayPacket extends Packet {
    public int slot;
    public String objective;

    public ScoreboardDisplayPacket() {
    }

    public ScoreboardDisplayPacket(int var1, ScoreboardObjective var2) {
        this.slot = var1;
        if (var2 == null) {
            this.objective = "";
        } else {
            this.objective = var2.getName();
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.slot = var1.readByte();
        this.objective = readString(var1, 16);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.slot);
        writeString(this.objective, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleScoreboardDisplay(this);
    }

    @Override
    public int getSize() {
        return 3 + this.objective.length();
    }
}

