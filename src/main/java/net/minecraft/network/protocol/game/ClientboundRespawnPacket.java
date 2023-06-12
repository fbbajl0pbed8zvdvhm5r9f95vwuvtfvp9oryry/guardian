package net.minecraft.network.protocol.game;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ClientboundRespawnPacket implements Packet<ClientGamePacketListener> {
    public static final byte KEEP_ATTRIBUTES = 1;
    public static final byte KEEP_ENTITY_DATA = 2;
    public static final byte KEEP_ALL_DATA = 3;
    private final ResourceKey<DimensionType> dimensionType;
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
    private final byte dataToKeep;
    private final Optional<GlobalPos> lastDeathLocation;
    private final int portalCooldown;

    public ClientboundRespawnPacket(
        ResourceKey<DimensionType> dimensionType,
        ResourceKey<Level> dimension,
        long seed,
        GameType playerGameType,
        @Nullable GameType previousPlayerGameType,
        boolean isDebug,
        boolean isFlat,
        byte dataToKeep,
        Optional<GlobalPos> lastDeathLocation,
        int portalCooldown
    ) {
        this.dimensionType = dimensionType;
        this.dimension = dimension;
        this.seed = seed;
        this.playerGameType = playerGameType;
        this.previousPlayerGameType = previousPlayerGameType;
        this.isDebug = isDebug;
        this.isFlat = isFlat;
        this.dataToKeep = dataToKeep;
        this.lastDeathLocation = lastDeathLocation;
        this.portalCooldown = portalCooldown;
    }

    public ClientboundRespawnPacket(FriendlyByteBuf buffer) {
        this.dimensionType = buffer.readResourceKey(Registries.DIMENSION_TYPE);
        this.dimension = buffer.readResourceKey(Registries.DIMENSION);
        this.seed = buffer.readLong();
        this.playerGameType = GameType.byId(buffer.readUnsignedByte());
        this.previousPlayerGameType = GameType.byNullableId(buffer.readByte());
        this.isDebug = buffer.readBoolean();
        this.isFlat = buffer.readBoolean();
        this.dataToKeep = buffer.readByte();
        this.lastDeathLocation = buffer.readOptional(FriendlyByteBuf::readGlobalPos);
        this.portalCooldown = buffer.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceKey(this.dimensionType);
        buffer.writeResourceKey(this.dimension);
        buffer.writeLong(this.seed);
        buffer.writeByte(this.playerGameType.getId());
        buffer.writeByte(GameType.getNullableId(this.previousPlayerGameType));
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeByte(this.dataToKeep);
        buffer.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        buffer.writeVarInt(this.portalCooldown);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRespawn(this);
    }

    public ResourceKey<DimensionType> getDimensionType() {
        return this.dimensionType;
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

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

    public boolean shouldKeep(byte data) {
        return (this.dataToKeep & data) != 0;
    }

    public Optional<GlobalPos> getLastDeathLocation() {
        return this.lastDeathLocation;
    }

    public int getPortalCooldown() {
        return this.portalCooldown;
    }
}

