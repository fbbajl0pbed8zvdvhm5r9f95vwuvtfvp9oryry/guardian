package net.minecraft.world.level.block.state.pattern;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockInWorld {
    private final LevelReader level;
    private final BlockPos pos;
    private final boolean loadChunks;
    private BlockState state;
    private BlockEntity entity;
    private boolean cachedEntity;

    public BlockInWorld(LevelReader levelReader, BlockPos blockPos, boolean bl) {
        this.level = levelReader;
        this.pos = blockPos.immutable();
        this.loadChunks = bl;
    }

    /**
     * Gets the block state as currently held, or (if it has not gotten it from the world) loads it from the world.
     * This will only look up the state from the world if {@link #forceLoad} is true or the block position is loaded.
     */
    public BlockState getState() {
        if (this.state == null && (this.loadChunks || this.level.hasChunkAt(this.pos))) {
            this.state = this.level.getBlockState(this.pos);
        }

        return this.state;
    }

    /**
     * Gets the tile entity as currently held, or (if it has not gotten it from the world) loads it from the world.
     */
    @Nullable
    public BlockEntity getEntity() {
        if (this.entity == null && !this.cachedEntity) {
            this.entity = this.level.getBlockEntity(this.pos);
            this.cachedEntity = true;
        }

        return this.entity;
    }

    public LevelReader getLevel() {
        return this.level;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * Creates a new {@link Predicate} that will match when the given {@link IBlockState} predicate matches.
     */
    public static Predicate<BlockInWorld> hasState(Predicate<BlockState> predicates) {
        return blockInWorld -> blockInWorld != null && predicates.test(blockInWorld.getState());
    }
}

