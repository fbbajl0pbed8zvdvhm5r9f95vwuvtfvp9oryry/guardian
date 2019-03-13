package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.GameMode;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;

public class PlayerRespawnS2CPacket implements Packet<ClientPlayPacketHandler> {
    private DimensionType dimension;
    private GameMode gameMode;
    private WorldGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(DimensionType dimensionType, WorldGeneratorType worldGeneratorType, GameMode gameMode) {
        this.dimension = dimensionType;
        this.gameMode = gameMode;
        this.generatorType = worldGeneratorType;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.dimension = DimensionType.byId(packetByteBuf.readInt());
        this.gameMode = GameMode.byId(packetByteBuf.readUnsignedByte());
        this.generatorType = WorldGeneratorType.byKey(packetByteBuf.readString(16));
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.dimension.getId());
        packetByteBuf.writeByte(this.gameMode.getId());
        packetByteBuf.writeString(this.generatorType.getKey());
    }

    @Environment(EnvType.CLIENT)
    public DimensionType getDimension() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public GameMode getGameMode() {
        return this.gameMode;
    }

    @Environment(EnvType.CLIENT)
    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }
}

