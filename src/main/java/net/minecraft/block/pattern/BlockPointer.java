package net.minecraft.block.pattern;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class BlockPointer {
    private final WorldView world;
    private final BlockPos pos;
    private final boolean loadChunks;
    private BlockState state;
    private BlockEntity blockEntity;
    private boolean hasBlockEntity;

    public BlockPointer(WorldView worldView, BlockPos blockPos, boolean bl) {
        this.world = worldView;
        this.pos = blockPos.immutable();
        this.loadChunks = bl;
    }

    public BlockState getState() {
        if (this.state == null && (this.loadChunks || this.world.isChunkLoaded(this.pos))) {
            this.state = this.world.getBlockState(this.pos);
        }

        return this.state;
    }

    @Nullable
    public BlockEntity getBlockEntity() {
        if (this.blockEntity == null && !this.hasBlockEntity) {
            this.blockEntity = this.world.getBlockEntity(this.pos);
            this.hasBlockEntity = true;
        }

        return this.blockEntity;
    }

    public WorldView getWorld() {
        return this.world;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public static Predicate<BlockPointer> hasState(Predicate<BlockState> predicate) {
        return blockPointer -> blockPointer != null && predicate.test(blockPointer.getState());
    }
}

