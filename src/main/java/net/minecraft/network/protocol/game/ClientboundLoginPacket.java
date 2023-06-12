package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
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

/**
 * @param seed First 8 bytes of the SHA-256 hash of the world's seed
 * @param showDeathScreen Set to false when the doImmediateRespawn gamerule is true
 */
public record ClientboundLoginPacket(
    int playerId,
    boolean hardcore,
    GameType gameType,
    @Nullable GameType previousGameType,
    Set<ResourceKey<Level>> levels,
    RegistryAccess.Frozen registryHolder,
    ResourceKey<DimensionType> dimensionType,
    ResourceKey<Level> dimension,
    long seed,
    int maxPlayers,
    int chunkRadius,
    int simulationDistance,
    boolean reducedDebugInfo,
    boolean showDeathScreen,
    boolean isDebug,
    boolean isFlat,
    Optional<GlobalPos> lastDeathLocation,
    int portalCooldown
) implements Packet<ClientGamePacketListener> {
    private static final RegistryOps<Tag> BUILTIN_CONTEXT_OPS = RegistryOps.create(
        NbtOps.INSTANCE, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)
    );

    public ClientboundLoginPacket(FriendlyByteBuf buffer) {
        this(
            buffer.readInt(),
            buffer.readBoolean(),
            GameType.byId(buffer.readByte()),
            GameType.byNullableId(buffer.readByte()),
            buffer.readCollection(Sets::newHashSetWithExpectedSize, bufferx -> bufferx.readResourceKey(Registries.DIMENSION)),
            buffer.readWithCodec(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC).freeze(),
            buffer.readResourceKey(Registries.DIMENSION_TYPE),
            buffer.readResourceKey(Registries.DIMENSION),
            buffer.readLong(),
            buffer.readVarInt(),
            buffer.readVarInt(),
            buffer.readVarInt(),
            buffer.readBoolean(),
            buffer.readBoolean(),
            buffer.readBoolean(),
            buffer.readBoolean(),
            buffer.readOptional(FriendlyByteBuf::readGlobalPos),
            buffer.readVarInt()
        );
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
        buffer.writeCollection(this.levels, FriendlyByteBuf::writeResourceKey);
        buffer.writeWithCodec(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC, this.registryHolder);
        buffer.writeResourceKey(this.dimensionType);
        buffer.writeResourceKey(this.dimension);
        buffer.writeLong(this.seed);
        buffer.writeVarInt(this.maxPlayers);
        buffer.writeVarInt(this.chunkRadius);
        buffer.writeVarInt(this.simulationDistance);
        buffer.writeBoolean(this.reducedDebugInfo);
        buffer.writeBoolean(this.showDeathScreen);
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        buffer.writeVarInt(this.portalCooldown);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleLogin(this);
    }
}

