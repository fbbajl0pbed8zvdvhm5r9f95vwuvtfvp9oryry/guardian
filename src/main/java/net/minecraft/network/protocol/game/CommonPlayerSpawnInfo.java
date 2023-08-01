package net.minecraft.network.protocol.game;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public record CommonPlayerSpawnInfo(ResourceKey<DimensionType> dimensionType, ResourceKey<Level> dimension, long seed, GameType gameType, @Nullable GameType previousGameType, boolean isDebug, boolean isFlat, Optional<GlobalPos> lastDeathLocation, int portalCooldown) {
    public CommonPlayerSpawnInfo(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readResourceKey(Registries.DIMENSION_TYPE), friendlyByteBuf.readResourceKey(Registries.DIMENSION), friendlyByteBuf.readLong(), GameType.byId(friendlyByteBuf.readByte()), GameType.byNullableId(friendlyByteBuf.readByte()), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readOptional(FriendlyByteBuf::readGlobalPos), friendlyByteBuf.readVarInt());
    }

    public CommonPlayerSpawnInfo(ResourceKey<DimensionType> resourceKey, ResourceKey<Level> resourceKey2, long l, GameType gameType, @Nullable GameType gameType2, boolean bl, boolean bl2, Optional<GlobalPos> optional, int i) {
        this.dimensionType = resourceKey;
        this.dimension = resourceKey2;
        this.seed = l;
        this.gameType = gameType;
        this.previousGameType = gameType2;
        this.isDebug = bl;
        this.isFlat = bl2;
        this.lastDeathLocation = optional;
        this.portalCooldown = i;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeResourceKey(this.dimensionType);
        friendlyByteBuf.writeResourceKey(this.dimension);
        friendlyByteBuf.writeLong(this.seed);
        friendlyByteBuf.writeByte(this.gameType.getId());
        friendlyByteBuf.writeByte(GameType.getNullableId(this.previousGameType));
        friendlyByteBuf.writeBoolean(this.isDebug);
        friendlyByteBuf.writeBoolean(this.isFlat);
        friendlyByteBuf.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        friendlyByteBuf.writeVarInt(this.portalCooldown);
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

    public GameType gameType() {
        return this.gameType;
    }

    @Nullable
    public GameType previousGameType() {
        return this.previousGameType;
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
}

