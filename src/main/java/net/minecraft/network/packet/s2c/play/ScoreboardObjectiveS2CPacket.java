package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.text.Text;

public class ScoreboardObjectiveS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String name;
    private Text displayName;
    private ScoreboardCriterion.RenderType renderType;
    private int action;

    public ScoreboardObjectiveS2CPacket() {
    }

    public ScoreboardObjectiveS2CPacket(ScoreboardObjective scoreboardObjective, int i) {
        this.name = scoreboardObjective.getName();
        this.displayName = scoreboardObjective.getDisplayName();
        this.renderType = scoreboardObjective.getRenderType();
        this.action = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.name = packetByteBuf.readString(16);
        this.action = packetByteBuf.readByte();
        if (this.action == 0 || this.action == 2) {
            this.displayName = packetByteBuf.readText();
            this.renderType = packetByteBuf.readEnum(ScoreboardCriterion.RenderType.class);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.name);
        packetByteBuf.writeByte(this.action);
        if (this.action == 0 || this.action == 2) {
            packetByteBuf.writeText(this.displayName);
            packetByteBuf.writeEnum(this.renderType);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleScoreboardObjective(this);
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public Text getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getAction() {
        return this.action;
    }

    @Environment(EnvType.CLIENT)
    public ScoreboardCriterion.RenderType getRenderType() {
        return this.renderType;
    }
}

