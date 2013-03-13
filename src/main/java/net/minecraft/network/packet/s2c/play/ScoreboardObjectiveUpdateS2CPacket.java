package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardObjectiveUpdateS2CPacket extends Packet {
    public String name;
    public String displayName;
    public int mode;

    public ScoreboardObjectiveUpdateS2CPacket() {
    }

    public ScoreboardObjectiveUpdateS2CPacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.mode = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.name = getString(var1, 16);
        this.displayName = getString(var1, 32);
        this.mode = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.name, var1);
        putString(this.displayName, var1);
        var1.writeByte(this.mode);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onScoreboardObjectiveUpdate(this);
    }

    @Override
    public int getSize() {
        return 2 + this.name.length() + 2 + this.displayName.length() + 1;
    }
}

