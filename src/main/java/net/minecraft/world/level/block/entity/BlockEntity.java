package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private final BlockEntityType<?> type;
    /**
     * the instance of the world the tile entity is in.
     */
    @Nullable
    protected Level level;
    protected BlockPos worldPosition = BlockPos.ZERO;
    protected boolean remove;
    @Nullable
    private BlockState blockState;
    private boolean hasLoggedInvalidStateBefore;

    public BlockEntity(BlockEntityType<?> blockEntityType) {
        this.type = blockEntityType;
    }

    @Nullable
    public Level getLevel() {
        return this.level;
    }

    public void setLevelAndPosition(Level level, BlockPos blockPos) {
        this.level = level;
        this.worldPosition = blockPos.immutable();
    }

    /**
     * @return whether this BlockEntity's level has been set
     */
    public boolean hasLevel() {
        return this.level != null;
    }

    public void load(BlockState blockState, CompoundTag compoundTag) {
        this.worldPosition = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
    }

    public CompoundTag save(CompoundTag tag) {
        return this.saveMetadata(tag);
    }

    private CompoundTag saveMetadata(CompoundTag tag) {
        ResourceLocation resourceLocation = BlockEntityType.getKey(this.getType());
        if (resourceLocation == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        tag.putString("id", resourceLocation.toString());
        tag.putInt("x", this.worldPosition.getX());
        tag.putInt("y", this.worldPosition.getY());
        tag.putInt("z", this.worldPosition.getZ());
        return tag;
    }

    @Nullable
    public static BlockEntity loadStatic(BlockState blockState, CompoundTag compoundTag) {
        String string = compoundTag.getString("id");
        return Registry.BLOCK_ENTITY_TYPE.getOptional(new ResourceLocation(string)).map(blockEntityType -> {
            try {
                return blockEntityType.create();
            } catch (Throwable throwable) {
                LOGGER.error("Failed to create block entity {}", string, throwable);
                return null;
            }
        }).map(blockEntity -> {
            try {
                blockEntity.load(blockState, compoundTag);
                return (BlockEntity)blockEntity;
            } catch (Throwable throwable) {
                LOGGER.error("Failed to load data for block entity {}", string, throwable);
                return null;
            }
        }).orElseGet(() -> {
            LOGGER.warn("Skipping BlockEntity with id {}", string);
            return null;
        });
    }

    /**
     * For tile entities, ensures the chunk containing the tile entity is saved to disk later - the game won't think it hasn't changed and skip it.
     */
    public void setChanged() {
        if (this.level != null) {
            this.blockState = this.level.getBlockState(this.worldPosition);
            this.level.blockEntityChanged(this.worldPosition, this);
            if (!this.blockState.isAir()) {
                this.level.updateNeighbourForOutputSignal(this.worldPosition, this.blockState.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double getViewDistance() {
        return 64.0;
    }

    public BlockPos getBlockPos() {
        return this.worldPosition;
    }

    public BlockState getBlockState() {
        if (this.blockState == null) {
            this.blockState = this.level.getBlockState(this.worldPosition);
        }

        return this.blockState;
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return null;
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    public CompoundTag getUpdateTag() {
        return this.saveMetadata(new CompoundTag());
    }

    public boolean isRemoved() {
        return this.remove;
    }

    /**
     * Marks this {@code BlockEntity} as no longer valid (removed from the level).
     */
    public void setRemoved() {
        this.remove = true;
    }

    /**
     * Marks this {@code BlockEntity} as valid again (no longer removed from the level).
     */
    public void clearRemoved() {
        this.remove = false;
    }

    /**
     * See {@link Block#eventReceived} for more information. This must return true serverside before it is called clientside.
     */
    public boolean triggerEvent(int id, int type) {
        return false;
    }

    public void clearCache() {
        this.blockState = null;
    }

    public void fillCrashReportCategory(CrashReportCategory reportCategory) {
        reportCategory.setDetail("Name", () -> Registry.BLOCK_ENTITY_TYPE.getKey(this.getType()) + " // " + this.getClass().getCanonicalName());
        if (this.level != null) {
            CrashReportCategory.populateBlockDetails(reportCategory, this.worldPosition, this.getBlockState());
            CrashReportCategory.populateBlockDetails(reportCategory, this.worldPosition, this.level.getBlockState(this.worldPosition));
        }
    }

    public void setPosition(BlockPos blockPos) {
        this.worldPosition = blockPos.immutable();
    }

    /**
     * Checks if players can use this tile entity to access operator (permission level 2) commands either directly or indirectly, such as give or setblock. A similar method exists for entities at {@link net.minecraft.entity.Entity#ignoreItemEntityData()}.<p>For example, {@link net.minecraft.tileentity.TileEntitySign#onlyOpsCanSetNbt() signs} (player right-clicking) and {@link net.minecraft.tileentity.TileEntityCommandBlock#onlyOpsCanSetNbt() command blocks} are considered accessible.</p>@return true if this block entity offers ways for unauthorized players to use restricted commands
     */
    public boolean onlyOpCanSetNbt() {
        return false;
    }

    public void rotate(Rotation rotation) {
    }

    public void mirror(Mirror mirror) {
    }

    public BlockEntityType<?> getType() {
        return this.type;
    }

    public void logInvalidState() {
        if (!this.hasLoggedInvalidStateBefore) {
            this.hasLoggedInvalidStateBefore = true;
            LOGGER.warn("Block entity invalid: {} @ {}", () -> Registry.BLOCK_ENTITY_TYPE.getKey(this.getType()), this::getBlockPos);
        }
    }
}

