package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.scoreboard.ServerScoreboard;

public class ScoreboardScoreS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String owner = "";
    @Nullable
    private String objective;
    private int score;
    private ServerScoreboard.UpdateMode updateMode;

    public ScoreboardScoreS2CPacket() {
    }

    public ScoreboardScoreS2CPacket(ServerScoreboard.UpdateMode updateMode, @Nullable String string, String string2, int i) {
        if (updateMode != ServerScoreboard.UpdateMode.REMOVE && string == null) {
            throw new IllegalArgumentException("Need an objective name");
        }

        this.owner = string2;
        this.objective = string;
        this.score = i;
        this.updateMode = updateMode;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.owner = packetByteBuf.readString(40);
        this.updateMode = packetByteBuf.readEnum(ServerScoreboard.UpdateMode.class);
        String string = packetByteBuf.readString(16);
        this.objective = Objects.equals(string, "") ? null : string;
        if (this.updateMode != ServerScoreboard.UpdateMode.REMOVE) {
            this.score = packetByteBuf.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.owner);
        packetByteBuf.writeEnum(this.updateMode);
        packetByteBuf.writeString(this.objective == null ? "" : this.objective);
        if (this.updateMode != ServerScoreboard.UpdateMode.REMOVE) {
            packetByteBuf.writeVarInt(this.score);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleScoreboardScore(this);
    }

    @Environment(EnvType.CLIENT)
    public String getOwner() {
        return this.owner;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public String getObjective() {
        return this.objective;
    }

    @Environment(EnvType.CLIENT)
    public int getScore() {
        return this.score;
    }

    @Environment(EnvType.CLIENT)
    public ServerScoreboard.UpdateMode getUpdateMode() {
        return this.updateMode;
    }
}

