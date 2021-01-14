package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ClientboundRespawnPacket implements Packet<ClientGamePacketListener> {
    private DimensionType dimensionType;
    private ResourceKey<Level> dimension;
    /**
     * First 8 bytes of the SHA-256 hash of the world's seed
     */
    private long seed;
    private GameType playerGameType;
    private GameType previousPlayerGameType;
    private boolean isDebug;
    private boolean isFlat;
    private boolean keepAllPlayerData;

    public ClientboundRespawnPacket() {
    }

    public ClientboundRespawnPacket(
        DimensionType dimensionType,
        ResourceKey<Level> dimension,
        long seed,
        GameType playerGameType,
        GameType previousPlayerGameType,
        boolean isDebug,
        boolean isFlat,
        boolean keepAllPlayerData
    ) {
        this.dimensionType = dimensionType;
        this.dimension = dimension;
        this.seed = seed;
        this.playerGameType = playerGameType;
        this.previousPlayerGameType = previousPlayerGameType;
        this.isDebug = isDebug;
        this.isFlat = isFlat;
        this.keepAllPlayerData = keepAllPlayerData;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRespawn(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.dimensionType = friendlyByteBuf.readWithCodec(DimensionType.CODEC).get();
        this.dimension = ResourceKey.create(Registry.DIMENSION_REGISTRY, friendlyByteBuf.readResourceLocation());
        this.seed = friendlyByteBuf.readLong();
        this.playerGameType = GameType.byId(friendlyByteBuf.readUnsignedByte());
        this.previousPlayerGameType = GameType.byId(friendlyByteBuf.readUnsignedByte());
        this.isDebug = friendlyByteBuf.readBoolean();
        this.isFlat = friendlyByteBuf.readBoolean();
        this.keepAllPlayerData = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeWithCodec(DimensionType.CODEC, () -> this.dimensionType);
        buffer.writeResourceLocation(this.dimension.location());
        buffer.writeLong(this.seed);
        buffer.writeByte(this.playerGameType.getId());
        buffer.writeByte(this.previousPlayerGameType.getId());
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeBoolean(this.keepAllPlayerData);
    }

    @Environment(EnvType.CLIENT)
    public DimensionType getDimensionType() {
        return this.dimensionType;
    }

    @Environment(EnvType.CLIENT)
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    /**
     * get value
     */
    @Environment(EnvType.CLIENT)
    public long getSeed() {
        return this.seed;
    }

    @Environment(EnvType.CLIENT)
    public GameType getPlayerGameType() {
        return this.playerGameType;
    }

    @Environment(EnvType.CLIENT)
    public GameType getPreviousPlayerGameType() {
        return this.previousPlayerGameType;
    }

    @Environment(EnvType.CLIENT)
    public boolean isDebug() {
        return this.isDebug;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlat() {
        return this.isFlat;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldKeepAllPlayerData() {
        return this.keepAllPlayerData;
    }
}

