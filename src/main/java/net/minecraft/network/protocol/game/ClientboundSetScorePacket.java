package net.minecraft.network.protocol.game;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.ServerScoreboard;

public class ClientboundSetScorePacket implements Packet<ClientGamePacketListener> {
    private final String owner;
    @Nullable
    private final String objectiveName;
    private final int score;
    private final ServerScoreboard.Method method;

    public ClientboundSetScorePacket(ServerScoreboard.Method method, @Nullable String objectiveName, String owner, int score) {
        if (method != ServerScoreboard.Method.REMOVE && objectiveName == null) {
            throw new IllegalArgumentException("Need an objective name");
        }

        this.owner = owner;
        this.objectiveName = objectiveName;
        this.score = score;
        this.method = method;
    }

    public ClientboundSetScorePacket(FriendlyByteBuf buffer) {
        this.owner = buffer.readUtf(40);
        this.method = buffer.readEnum(ServerScoreboard.Method.class);
        String string = buffer.readUtf(16);
        this.objectiveName = Objects.equals(string, "") ? null : string;
        if (this.method != ServerScoreboard.Method.REMOVE) {
            this.score = buffer.readVarInt();
        } else {
            this.score = 0;
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.owner);
        buffer.writeEnum(this.method);
        buffer.writeUtf(this.objectiveName == null ? "" : this.objectiveName);
        if (this.method != ServerScoreboard.Method.REMOVE) {
            buffer.writeVarInt(this.score);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetScore(this);
    }

    public String getOwner() {
        return this.owner;
    }

    @Nullable
    public String getObjectiveName() {
        return this.objectiveName;
    }

    public int getScore() {
        return this.score;
    }

    public ServerScoreboard.Method getMethod() {
        return this.method;
    }
}

