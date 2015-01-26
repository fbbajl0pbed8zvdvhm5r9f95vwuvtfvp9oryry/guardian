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

public class PlayerRespawnS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int dimension;
    private Difficulty difficulty;
    private WorldSettings.GameMode gameMode;
    private WorldGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int i, Difficulty difficulty, WorldGeneratorType worldGeneratorType, WorldSettings.GameMode gameMode) {
        this.dimension = i;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.generatorType = worldGeneratorType;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.dimension = packetByteBuf.readInt();
        this.difficulty = Difficulty.byId(packetByteBuf.readUnsignedByte());
        this.gameMode = WorldSettings.GameMode.byId(packetByteBuf.readUnsignedByte());
        this.generatorType = WorldGeneratorType.byKey(packetByteBuf.readString(16));
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.dimension);
        packetByteBuf.writeByte(this.difficulty.getId());
        packetByteBuf.writeByte(this.gameMode.getId());
        packetByteBuf.writeString(this.generatorType.getKey());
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
    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    @Environment(EnvType.CLIENT)
    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }
}

