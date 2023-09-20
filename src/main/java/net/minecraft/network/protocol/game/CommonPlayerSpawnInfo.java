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

public record CommonPlayerSpawnInfo(
    ResourceKey<DimensionType> dimensionType,
    ResourceKey<Level> dimension,
    long seed,
    GameType gameType,
    @Nullable GameType previousGameType,
    boolean isDebug,
    boolean isFlat,
    Optional<GlobalPos> lastDeathLocation,
    int portalCooldown
) {
    public CommonPlayerSpawnInfo(FriendlyByteBuf buffer) {
        this(
            buffer.readResourceKey(Registries.DIMENSION_TYPE),
            buffer.readResourceKey(Registries.DIMENSION),
            buffer.readLong(),
            GameType.byId(buffer.readByte()),
            GameType.byNullableId(buffer.readByte()),
            buffer.readBoolean(),
            buffer.readBoolean(),
            buffer.readOptional(FriendlyByteBuf::readGlobalPos),
            buffer.readVarInt()
        );
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceKey(this.dimensionType);
        buffer.writeResourceKey(this.dimension);
        buffer.writeLong(this.seed);
        buffer.writeByte(this.gameType.getId());
        buffer.writeByte(GameType.getNullableId(this.previousGameType));
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        buffer.writeVarInt(this.portalCooldown);
    }
}

