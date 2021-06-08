package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ClientboundLoginPacket implements Packet<ClientGamePacketListener> {
    private static final int HARDCORE_FLAG = 8;
    private final int playerId;
    /**
     * First 8 bytes of the SHA-256 hash of the world's seed
     */
    private final long seed;
    private final boolean hardcore;
    private final GameType gameType;
    @Nullable
    private final GameType previousGameType;
    private final Set<ResourceKey<Level>> levels;
    private final RegistryAccess.RegistryHolder registryHolder;
    private final DimensionType dimensionType;
    private final ResourceKey<Level> dimension;
    private final int maxPlayers;
    private final int chunkRadius;
    private final boolean reducedDebugInfo;
    /**
     * Set to false when the doImmediateRespawn gamerule is true
     */
    private final boolean showDeathScreen;
    private final boolean isDebug;
    private final boolean isFlat;

    public ClientboundLoginPacket(
        int playerId,
        GameType gameType,
        @Nullable GameType previousGameType,
        long seed,
        boolean hardcore,
        Set<ResourceKey<Level>> levels,
        RegistryAccess.RegistryHolder registryHolder,
        DimensionType dimensionType,
        ResourceKey<Level> dimension,
        int maxPlayers,
        int chunkRadius,
        boolean reducedDebugInfo,
        boolean showDeathScreen,
        boolean isDebug,
        boolean isFlat
    ) {
        this.playerId = playerId;
        this.levels = levels;
        this.registryHolder = registryHolder;
        this.dimensionType = dimensionType;
        this.dimension = dimension;
        this.seed = seed;
        this.gameType = gameType;
        this.previousGameType = previousGameType;
        this.maxPlayers = maxPlayers;
        this.hardcore = hardcore;
        this.chunkRadius = chunkRadius;
        this.reducedDebugInfo = reducedDebugInfo;
        this.showDeathScreen = showDeathScreen;
        this.isDebug = isDebug;
        this.isFlat = isFlat;
    }

    public ClientboundLoginPacket(FriendlyByteBuf buffer) {
        this.playerId = buffer.readInt();
        this.hardcore = buffer.readBoolean();
        this.gameType = GameType.byId(buffer.readByte());
        this.previousGameType = GameType.byNullableId(buffer.readByte());
        this.levels = buffer.readCollection(
            Sets::newHashSetWithExpectedSize, friendlyByteBuf -> ResourceKey.create(Registry.DIMENSION_REGISTRY, friendlyByteBuf.readResourceLocation())
        );
        this.registryHolder = buffer.readWithCodec(RegistryAccess.RegistryHolder.NETWORK_CODEC);
        this.dimensionType = buffer.readWithCodec(DimensionType.CODEC).get();
        this.dimension = ResourceKey.create(Registry.DIMENSION_REGISTRY, buffer.readResourceLocation());
        this.seed = buffer.readLong();
        this.maxPlayers = buffer.readVarInt();
        this.chunkRadius = buffer.readVarInt();
        this.reducedDebugInfo = buffer.readBoolean();
        this.showDeathScreen = buffer.readBoolean();
        this.isDebug = buffer.readBoolean();
        this.isFlat = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.playerId);
        buffer.writeBoolean(this.hardcore);
        buffer.writeByte(this.gameType.getId());
        buffer.writeByte(GameType.getNullableId(this.previousGameType));
        buffer.writeCollection(this.levels, (friendlyByteBuf, resourceKey) -> friendlyByteBuf.writeResourceLocation(resourceKey.location()));
        buffer.writeWithCodec(RegistryAccess.RegistryHolder.NETWORK_CODEC, this.registryHolder);
        buffer.writeWithCodec(DimensionType.CODEC, () -> this.dimensionType);
        buffer.writeResourceLocation(this.dimension.location());
        buffer.writeLong(this.seed);
        buffer.writeVarInt(this.maxPlayers);
        buffer.writeVarInt(this.chunkRadius);
        buffer.writeBoolean(this.reducedDebugInfo);
        buffer.writeBoolean(this.showDeathScreen);
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleLogin(this);
    }

    public int getPlayerId() {
        return this.playerId;
    }

    /**
     * get value
     */
    public long getSeed() {
        return this.seed;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public GameType getGameType() {
        return this.gameType;
    }

    @Nullable
    public GameType getPreviousGameType() {
        return this.previousGameType;
    }

    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    public RegistryAccess registryAccess() {
        return this.registryHolder;
    }

    public DimensionType getDimensionType() {
        return this.dimensionType;
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    public int getChunkRadius() {
        return this.chunkRadius;
    }

    public boolean isReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public boolean shouldShowDeathScreen() {
        return this.showDeathScreen;
    }

    public boolean isDebug() {
        return this.isDebug;
    }

    public boolean isFlat() {
        return this.isFlat;
    }
}

