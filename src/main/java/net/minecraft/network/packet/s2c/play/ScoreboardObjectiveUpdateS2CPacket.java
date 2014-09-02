package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2292;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.PacketByteBuf;

public class ScoreboardObjectiveUpdateS2CPacket implements Packet {
    private String name;
    private String displayName;
    private class_2292 field_11670;
    private int mode;

    public ScoreboardObjectiveUpdateS2CPacket() {
    }

    public ScoreboardObjectiveUpdateS2CPacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.field_11670 = var1.getCriterion().method_9367();
        this.mode = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(16);
        this.mode = var1.readByte();
        if (this.mode == 0 || this.mode == 2) {
            this.displayName = var1.readString(32);
            this.field_11670 = class_2292.method_9369(var1.readString(16));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeByte(this.mode);
        if (this.mode == 0 || this.mode == 2) {
            var1.writeString(this.displayName);
            var1.writeString(this.field_11670.method_9368());
        }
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

    @Environment(EnvType.CLIENT)
    public class_2292 method_10682() {
        return this.field_11670;
    }
}

