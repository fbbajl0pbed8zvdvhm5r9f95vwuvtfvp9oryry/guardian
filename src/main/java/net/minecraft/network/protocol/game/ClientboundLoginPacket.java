package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ClientboundLoginPacket implements Packet<ClientGamePacketListener> {
    private int playerId;
    /**
     * First 8 bytes of the SHA-256 hash of the world's seed
     */
    private long seed;
    private boolean hardcore;
    private GameType gameType;
    private GameType previousGameType;
    private Set<ResourceKey<Level>> levels;
    private RegistryAccess.RegistryHolder registryHolder;
    private DimensionType dimensionType;
    private ResourceKey<Level> dimension;
    private int maxPlayers;
    private int chunkRadius;
    private boolean reducedDebugInfo;
    /**
     * Set to false when the doImmediateRespawn gamerule is true
     */
    private boolean showDeathScreen;
    private boolean isDebug;
    private boolean isFlat;

    public ClientboundLoginPacket() {
    }

    public ClientboundLoginPacket(
        int playerId,
        GameType gameType,
        GameType previousGameType,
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

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.playerId = friendlyByteBuf.readInt();
        this.hardcore = friendlyByteBuf.readBoolean();
        this.gameType = GameType.byId(friendlyByteBuf.readByte());
        this.previousGameType = GameType.byId(friendlyByteBuf.readByte());
        int i = friendlyByteBuf.readVarInt();
        this.levels = Sets.newHashSet();

        for (int j = 0; j < i; j++) {
            this.levels.add(ResourceKey.create(Registry.DIMENSION_REGISTRY, friendlyByteBuf.readResourceLocation()));
        }

        this.registryHolder = friendlyByteBuf.readWithCodec(RegistryAccess.RegistryHolder.NETWORK_CODEC);
        this.dimensionType = friendlyByteBuf.readWithCodec(DimensionType.CODEC).get();
        this.dimension = ResourceKey.create(Registry.DIMENSION_REGISTRY, friendlyByteBuf.readResourceLocation());
        this.seed = friendlyByteBuf.readLong();
        this.maxPlayers = friendlyByteBuf.readVarInt();
        this.chunkRadius = friendlyByteBuf.readVarInt();
        this.reducedDebugInfo = friendlyByteBuf.readBoolean();
        this.showDeathScreen = friendlyByteBuf.readBoolean();
        this.isDebug = friendlyByteBuf.readBoolean();
        this.isFlat = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeInt(this.playerId);
        buffer.writeBoolean(this.hardcore);
        buffer.writeByte(this.gameType.getId());
        buffer.writeByte(this.previousGameType.getId());
        buffer.writeVarInt(this.levels.size());

        for (ResourceKey<Level> resourceKey : this.levels) {
            buffer.writeResourceLocation(resourceKey.location());
        }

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

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.playerId;
    }

    /**
     * get value
     */
    @Environment(EnvType.CLIENT)
    public long getSeed() {
        return this.seed;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHardcore() {
        return this.hardcore;
    }

    @Environment(EnvType.CLIENT)
    public GameType getGameType() {
        return this.gameType;
    }

    @Environment(EnvType.CLIENT)
    public GameType getPreviousGameType() {
        return this.previousGameType;
    }

    @Environment(EnvType.CLIENT)
    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    @Environment(EnvType.CLIENT)
    public RegistryAccess registryAccess() {
        return this.registryHolder;
    }

    @Environment(EnvType.CLIENT)
    public DimensionType getDimensionType() {
        return this.dimensionType;
    }

    @Environment(EnvType.CLIENT)
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkRadius() {
        return this.chunkRadius;
    }

    @Environment(EnvType.CLIENT)
    public boolean isReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldShowDeathScreen() {
        return this.showDeathScreen;
    }

    @Environment(EnvType.CLIENT)
    public boolean isDebug() {
        return this.isDebug;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlat() {
        return this.isFlat;
    }
}

