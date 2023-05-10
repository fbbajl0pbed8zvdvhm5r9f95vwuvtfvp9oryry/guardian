package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public record ClientboundLoginPacket(int playerId, boolean hardcore, GameType gameType, @Nullable GameType previousGameType, Set<ResourceKey<Level>> levels, RegistryAccess.Frozen registryHolder, ResourceKey<DimensionType> dimensionType, ResourceKey<Level> dimension, long seed, int maxPlayers, int chunkRadius, int simulationDistance, boolean reducedDebugInfo, boolean showDeathScreen, boolean isDebug, boolean isFlat, Optional<GlobalPos> lastDeathLocation, int portalCooldown) implements Packet<ClientGamePacketListener> {
    private static final RegistryOps<Tag> BUILTIN_CONTEXT_OPS;

    public ClientboundLoginPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readInt(), friendlyByteBuf.readBoolean(), GameType.byId(friendlyByteBuf.readByte()), GameType.byNullableId(friendlyByteBuf.readByte()), (Set)friendlyByteBuf.readCollection(Sets::newHashSetWithExpectedSize, (friendlyByteBufx) -> {
            return friendlyByteBufx.readResourceKey(Registries.DIMENSION);
        }), ((RegistryAccess)friendlyByteBuf.readWithCodec(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC)).freeze(), friendlyByteBuf.readResourceKey(Registries.DIMENSION_TYPE), friendlyByteBuf.readResourceKey(Registries.DIMENSION), friendlyByteBuf.readLong(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readOptional(FriendlyByteBuf::readGlobalPos), friendlyByteBuf.readVarInt());
    }

    public ClientboundLoginPacket(int i, boolean bl, GameType gameType, @Nullable GameType gameType2, Set<ResourceKey<Level>> set, RegistryAccess.Frozen frozen, ResourceKey<DimensionType> resourceKey, ResourceKey<Level> resourceKey2, long l, int j, int k, int m, boolean bl2, boolean bl3, boolean bl4, boolean bl5, Optional<GlobalPos> optional, int n) {
        this.playerId = i;
        this.hardcore = bl;
        this.gameType = gameType;
        this.previousGameType = gameType2;
        this.levels = set;
        this.registryHolder = frozen;
        this.dimensionType = resourceKey;
        this.dimension = resourceKey2;
        this.seed = l;
        this.maxPlayers = j;
        this.chunkRadius = k;
        this.simulationDistance = m;
        this.reducedDebugInfo = bl2;
        this.showDeathScreen = bl3;
        this.isDebug = bl4;
        this.isFlat = bl5;
        this.lastDeathLocation = optional;
        this.portalCooldown = n;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeInt(this.playerId);
        friendlyByteBuf.writeBoolean(this.hardcore);
        friendlyByteBuf.writeByte(this.gameType.getId());
        friendlyByteBuf.writeByte(GameType.getNullableId(this.previousGameType));
        friendlyByteBuf.writeCollection(this.levels, FriendlyByteBuf::writeResourceKey);
        friendlyByteBuf.writeWithCodec(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC, this.registryHolder);
        friendlyByteBuf.writeResourceKey(this.dimensionType);
        friendlyByteBuf.writeResourceKey(this.dimension);
        friendlyByteBuf.writeLong(this.seed);
        friendlyByteBuf.writeVarInt(this.maxPlayers);
        friendlyByteBuf.writeVarInt(this.chunkRadius);
        friendlyByteBuf.writeVarInt(this.simulationDistance);
        friendlyByteBuf.writeBoolean(this.reducedDebugInfo);
        friendlyByteBuf.writeBoolean(this.showDeathScreen);
        friendlyByteBuf.writeBoolean(this.isDebug);
        friendlyByteBuf.writeBoolean(this.isFlat);
        friendlyByteBuf.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        friendlyByteBuf.writeVarInt(this.portalCooldown);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleLogin(this);
    }

    public int playerId() {
        return this.playerId;
    }

    public boolean hardcore() {
        return this.hardcore;
    }

    public GameType gameType() {
        return this.gameType;
    }

    @Nullable
    public GameType previousGameType() {
        return this.previousGameType;
    }

    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    public RegistryAccess.Frozen registryHolder() {
        return this.registryHolder;
    }

    public ResourceKey<DimensionType> dimensionType() {
        return this.dimensionType;
    }

    public ResourceKey<Level> dimension() {
        return this.dimension;
    }

    public long seed() {
        return this.seed;
    }

    public int maxPlayers() {
        return this.maxPlayers;
    }

    public int chunkRadius() {
        return this.chunkRadius;
    }

    public int simulationDistance() {
        return this.simulationDistance;
    }

    public boolean reducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public boolean showDeathScreen() {
        return this.showDeathScreen;
    }

    public boolean isDebug() {
        return this.isDebug;
    }

    public boolean isFlat() {
        return this.isFlat;
    }

    public Optional<GlobalPos> lastDeathLocation() {
        return this.lastDeathLocation;
    }

    public int portalCooldown() {
        return this.portalCooldown;
    }

    static {
        BUILTIN_CONTEXT_OPS = RegistryOps.create(NbtOps.INSTANCE, (HolderLookup.Provider)RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }
}

