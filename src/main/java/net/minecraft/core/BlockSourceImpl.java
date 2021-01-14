package net.minecraft.core;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockSourceImpl implements BlockSource {
    private final ServerLevel level;
    private final BlockPos pos;

    public BlockSourceImpl(ServerLevel level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    @Override
    public ServerLevel getLevel() {
        return this.level;
    }

    @Override
    public double x() {
        return this.pos.getX() + 0.5;
    }

    @Override
    public double y() {
        return this.pos.getY() + 0.5;
    }

    @Override
    public double z() {
        return this.pos.getZ() + 0.5;
    }

    @Override
    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * Gets the block state of this position and returns it.
     * @return Block state in this position
     */
    @Override
    public BlockState getBlockState() {
        return this.level.getBlockState(this.pos);
    }

    @Override
    public <T extends BlockEntity> T getEntity() {
        return (T)this.level.getBlockEntity(this.pos);
    }
}

