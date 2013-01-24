package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardObjectivePacket extends Packet {
    public String name;
    public String displayName;
    public int action;

    public ScoreboardObjectivePacket() {
    }

    public ScoreboardObjectivePacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.action = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.name = readString(var1, 16);
        this.displayName = readString(var1, 32);
        this.action = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.name, var1);
        writeString(this.displayName, var1);
        var1.writeByte(this.action);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleScoreboardObjective(this);
    }

    @Override
    public int getSize() {
        return 2 + this.name.length() + 2 + this.displayName.length() + 1;
    }
}

