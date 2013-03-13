package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardDisplayS2CPacket extends Packet {
    public int slot;
    public String name;

    public ScoreboardDisplayS2CPacket() {
    }

    public ScoreboardDisplayS2CPacket(int var1, ScoreboardObjective var2) {
        this.slot = var1;
        if (var2 == null) {
            this.name = "";
        } else {
            this.name = var2.getName();
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.slot = var1.readByte();
        this.name = getString(var1, 16);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.slot);
        putString(this.name, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onScoreboardDisplay(this);
    }

    @Override
    public int getSize() {
        return 3 + this.name.length();
    }
}

