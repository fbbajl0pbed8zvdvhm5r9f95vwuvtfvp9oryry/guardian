package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;

public class LoginS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int gameVersion;
    private boolean hardcore;
    private WorldSettings.GameMode gameMode;
    private int dimension;
    private Difficulty difficulty;
    private int maxPlayerCount;
    private WorldGeneratorType generatorType;
    private boolean reducedDebugInfo;

    public LoginS2CPacket() {
    }

    public LoginS2CPacket(
        int i, WorldSettings.GameMode gameMode, boolean bl, int j, Difficulty difficulty, int k, WorldGeneratorType worldGeneratorType, boolean bl2
    ) {
        this.gameVersion = i;
        this.dimension = j;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.maxPlayerCount = k;
        this.hardcore = bl;
        this.generatorType = worldGeneratorType;
        this.reducedDebugInfo = bl2;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.gameVersion = packetByteBuf.readInt();
        int i = packetByteBuf.readUnsignedByte();
        this.hardcore = (i & 8) == 8;
        i &= -9;
        this.gameMode = WorldSettings.GameMode.byId(i);
        this.dimension = packetByteBuf.readByte();
        this.difficulty = Difficulty.byId(packetByteBuf.readUnsignedByte());
        this.maxPlayerCount = packetByteBuf.readUnsignedByte();
        this.generatorType = WorldGeneratorType.byKey(packetByteBuf.readString(16));
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }

        this.reducedDebugInfo = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.gameVersion);
        int i = this.gameMode.getId();
        if (this.hardcore) {
            i |= 8;
        }

        packetByteBuf.writeByte(i);
        packetByteBuf.writeByte(this.dimension);
        packetByteBuf.writeByte(this.difficulty.getId());
        packetByteBuf.writeByte(this.maxPlayerCount);
        packetByteBuf.writeString(this.generatorType.getKey());
        packetByteBuf.writeBoolean(this.reducedDebugInfo);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleLogin(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.gameVersion;
    }

    @Environment(EnvType.CLIENT)
    public boolean getHardcore() {
        return this.hardcore;
    }

    @Environment(EnvType.CLIENT)
    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    @Environment(EnvType.CLIENT)
    public int getDimension() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    @Environment(EnvType.CLIENT)
    public int getMaxPlayerCount() {
        return this.maxPlayerCount;
    }

    @Environment(EnvType.CLIENT)
    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }

    @Environment(EnvType.CLIENT)
    public boolean getReducedDebugInfo() {
        return this.reducedDebugInfo;
    }
}

