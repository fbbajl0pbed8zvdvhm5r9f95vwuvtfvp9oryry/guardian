package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.PacketByteBuf;

public class ScoreboardObjectiveUpdateS2CPacket extends Packet {
    private String name;
    private String displayName;
    private int mode;

    public ScoreboardObjectiveUpdateS2CPacket() {
    }

    public ScoreboardObjectiveUpdateS2CPacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.mode = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(16);
        this.displayName = var1.readString(32);
        this.mode = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.name);
        var1.method_7423(this.displayName);
        var1.writeByte(this.mode);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onScoreboardObjectiveUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getMode() {
        return this.mode;
    }
}

