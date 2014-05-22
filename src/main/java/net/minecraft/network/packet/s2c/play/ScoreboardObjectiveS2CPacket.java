package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;

public class ScoreboardObjectiveS2CPacket implements Packet {
    private String name;
    private String displayName;
    private ScoreboardCriterion__RenderType renderType;
    private int action;

    public ScoreboardObjectiveS2CPacket() {
    }

    public ScoreboardObjectiveS2CPacket(ScoreboardObjective var1, int var2) {
        this.name = var1.getName();
        this.displayName = var1.getDisplayName();
        this.renderType = var1.getCriterion().getRenderType();
        this.action = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(16);
        this.action = var1.readByte();
        if (this.action == 0 || this.action == 2) {
            this.displayName = var1.readString(32);
            this.renderType = ScoreboardCriterion__RenderType.byKey(var1.readString(16));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeByte(this.action);
        if (this.action == 0 || this.action == 2) {
            var1.writeString(this.displayName);
            var1.writeString(this.renderType.getKey());
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleScoreboardObjective(this);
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
    public int getAction() {
        return this.action;
    }

    @Environment(EnvType.CLIENT)
    public ScoreboardCriterion__RenderType getRenderType() {
        return this.renderType;
    }
}

