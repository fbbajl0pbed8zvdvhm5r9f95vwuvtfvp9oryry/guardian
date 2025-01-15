package net.minecraft.commands.arguments.blocks;

import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockInput implements Predicate<BlockInWorld> {
    private final BlockState state;
    private final Set<Property<?>> properties;
    @Nullable
    private final CompoundTag tag;

    public BlockInput(BlockState blockState, Set<Property<?>> set, @Nullable CompoundTag compoundTag) {
        this.state = blockState;
        this.properties = set;
        this.tag = compoundTag;
    }

    public BlockState getState() {
        return this.state;
    }

    public Set<Property<?>> getDefinedProperties() {
        return this.properties;
    }

    public boolean test(BlockInWorld blockInWorld) {
        BlockState blockState = blockInWorld.getState();
        if (!blockState.is(this.state.getBlock())) {
            return false;
        }

        for (Property<?> property : this.properties) {
            if (blockState.getValue(property) != this.state.getValue(property)) {
                return false;
            }
        }

        if (this.tag == null) {
            return true;
        }

        BlockEntity blockEntity = blockInWorld.getEntity();
        return blockEntity != null && NbtUtils.compareNbt(this.tag, blockEntity.saveWithFullMetadata(blockInWorld.getLevel().registryAccess()), true);
    }

    public boolean test(ServerLevel serverLevel, BlockPos blockPos) {
        return this.test(new BlockInWorld(serverLevel, blockPos, false));
    }

    public boolean place(ServerLevel serverLevel, BlockPos blockPos, int i) {
        BlockState blockState = (i & 16) != 0 ? this.state : Block.updateFromNeighbourShapes(this.state, serverLevel, blockPos);
        if (blockState.isAir()) {
            blockState = this.state;
        }

        blockState = this.overwriteWithDefinedProperties(blockState);
        boolean bl = false;
        if (serverLevel.setBlock(blockPos, blockState, i)) {
            bl = true;
        }

        if (this.tag != null) {
            BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
            if (blockEntity != null) {
                CompoundTag compoundTag = blockEntity.saveWithoutMetadata(serverLevel.registryAccess());
                blockEntity.loadWithComponents(this.tag, serverLevel.registryAccess());
                CompoundTag compoundTag2 = blockEntity.saveWithoutMetadata(serverLevel.registryAccess());
                if (!compoundTag2.equals(compoundTag)) {
                    bl = true;
                    blockEntity.setChanged();
                    serverLevel.getChunkSource().blockChanged(blockPos);
                }
            }
        }

        return bl;
    }

    private BlockState overwriteWithDefinedProperties(BlockState blockState) {
        if (blockState == this.state) {
            return blockState;
        }

        for (Property<?> property : this.properties) {
            blockState = copyProperty(blockState, this.state, property);
        }

        return blockState;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState blockState, BlockState blockState2, Property<T> property) {
        return blockState.trySetValue(property, blockState2.getValue(property));
    }
}

