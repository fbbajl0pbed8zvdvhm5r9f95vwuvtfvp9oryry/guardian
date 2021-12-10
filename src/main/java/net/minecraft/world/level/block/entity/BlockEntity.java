package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private final BlockEntityType<?> type;
    @Nullable
    protected Level level;
    protected final BlockPos worldPosition;
    protected boolean remove;
    private BlockState blockState;

    public BlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        this.type = type;
        this.worldPosition = worldPosition.immutable();
        this.blockState = blockState;
    }

    public static BlockPos getPosFromTag(CompoundTag compoundTag) {
        return new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
    }

    @Nullable
    public Level getLevel() {
        return this.level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    /**
     * @return whether this BlockEntity's level has been set
     */
    public boolean hasLevel() {
        return this.level != null;
    }

    public void load(CompoundTag tag) {
    }

    protected void saveAdditional(CompoundTag tag) {
    }

    public final CompoundTag saveWithFullMetadata() {
        CompoundTag compoundTag = this.saveWithoutMetadata();
        this.saveMetadata(compoundTag);
        return compoundTag;
    }

    public final CompoundTag saveWithId() {
        CompoundTag compoundTag = this.saveWithoutMetadata();
        this.saveId(compoundTag);
        return compoundTag;
    }

    public final CompoundTag saveWithoutMetadata() {
        CompoundTag compoundTag = new CompoundTag();
        this.saveAdditional(compoundTag);
        return compoundTag;
    }

    private void saveId(CompoundTag compoundTag) {
        ResourceLocation resourceLocation = BlockEntityType.getKey(this.getType());
        if (resourceLocation == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        compoundTag.putString("id", resourceLocation.toString());
    }

    public static void addEntityType(CompoundTag compoundTag, BlockEntityType<?> blockEntityType) {
        compoundTag.putString("id", BlockEntityType.getKey(blockEntityType).toString());
    }

    public void saveToItem(ItemStack itemStack) {
        BlockItem.setBlockEntityData(itemStack, this.getType(), this.saveWithoutMetadata());
    }

    private void saveMetadata(CompoundTag compoundTag) {
        this.saveId(compoundTag);
        compoundTag.putInt("x", this.worldPosition.getX());
        compoundTag.putInt("y", this.worldPosition.getY());
        compoundTag.putInt("z", this.worldPosition.getZ());
    }

    @Nullable
    public static BlockEntity loadStatic(BlockPos pos, BlockState state, CompoundTag tag) {
        String string = tag.getString("id");
        ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
        if (resourceLocation == null) {
            LOGGER.error("Block entity has invalid type: {}", string);
            return null;
        } else {
            return Registry.BLOCK_ENTITY_TYPE.getOptional(resourceLocation).map(type -> {
                try {
                    return type.create(pos, state);
                } catch (Throwable throwable) {
                    LOGGER.error("Failed to create block entity {}", string, throwable);
                    return null;
                }
            }).map(blockEntity -> {
                try {
                    blockEntity.load(tag);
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
    }

    public void setChanged() {
        if (this.level != null) {
            setChanged(this.level, this.worldPosition, this.blockState);
        }
    }

    protected static void setChanged(Level level, BlockPos pos, BlockState state) {
        level.blockEntityChanged(pos);
        if (!state.isAir()) {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    public BlockPos getBlockPos() {
        return this.worldPosition;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return null;
    }

    public CompoundTag getUpdateTag() {
        return new CompoundTag();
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

    public boolean triggerEvent(int id, int type) {
        return false;
    }

    public void fillCrashReportCategory(CrashReportCategory reportCategory) {
        reportCategory.setDetail("Name", () -> Registry.BLOCK_ENTITY_TYPE.getKey(this.getType()) + " // " + this.getClass().getCanonicalName());
        if (this.level != null) {
            CrashReportCategory.populateBlockDetails(reportCategory, this.level, this.worldPosition, this.getBlockState());
            CrashReportCategory.populateBlockDetails(reportCategory, this.level, this.worldPosition, this.level.getBlockState(this.worldPosition));
        }
    }

    public boolean onlyOpCanSetNbt() {
        return false;
    }

    public BlockEntityType<?> getType() {
        return this.type;
    }

    @Deprecated
    public void setBlockState(BlockState blockState) {
        this.blockState = blockState;
    }
}

