package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ClientboundRespawnPacket implements Packet<ClientGamePacketListener> {
    private final Holder<DimensionType> dimensionType;
    private final ResourceKey<Level> dimension;
    /**
     * First 8 bytes of the SHA-256 hash of the world's seed
     */
    private final long seed;
    private final GameType playerGameType;
    @Nullable
    private final GameType previousPlayerGameType;
    private final boolean isDebug;
    private final boolean isFlat;
    private final boolean keepAllPlayerData;

    public ClientboundRespawnPacket(
        Holder<DimensionType> dimensionType,
        ResourceKey<Level> dimension,
        long seed,
        GameType playerGameType,
        @Nullable GameType previousPlayerGameType,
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

    public ClientboundRespawnPacket(FriendlyByteBuf buffer) {
        this.dimensionType = buffer.readWithCodec(DimensionType.CODEC);
        this.dimension = ResourceKey.create(Registry.DIMENSION_REGISTRY, buffer.readResourceLocation());
        this.seed = buffer.readLong();
        this.playerGameType = GameType.byId(buffer.readUnsignedByte());
        this.previousPlayerGameType = GameType.byNullableId(buffer.readByte());
        this.isDebug = buffer.readBoolean();
        this.isFlat = buffer.readBoolean();
        this.keepAllPlayerData = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeWithCodec(DimensionType.CODEC, this.dimensionType);
        buffer.writeResourceLocation(this.dimension.location());
        buffer.writeLong(this.seed);
        buffer.writeByte(this.playerGameType.getId());
        buffer.writeByte(GameType.getNullableId(this.previousPlayerGameType));
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeBoolean(this.keepAllPlayerData);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRespawn(this);
    }

    public Holder<DimensionType> getDimensionType() {
        return this.dimensionType;
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    /**
     * get value
     */
    public long getSeed() {
        return this.seed;
    }

    public GameType getPlayerGameType() {
        return this.playerGameType;
    }

    @Nullable
    public GameType getPreviousPlayerGameType() {
        return this.previousPlayerGameType;
    }

    public boolean isDebug() {
        return this.isDebug;
    }

    public boolean isFlat() {
        return this.isFlat;
    }

    public boolean shouldKeepAllPlayerData() {
        return this.keepAllPlayerData;
    }
}

