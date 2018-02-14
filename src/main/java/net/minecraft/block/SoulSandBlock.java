package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SoulSandBlock extends Block {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.875, 1.0);

    public SoulSandBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        entity.velocityX *= 0.4;
        entity.velocityZ *= 0.4;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.m_04974213(world, blockPos);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }

    private void m_04974213(World world, BlockPos blockPos) {
        Blocks.BUBBLE_COLUMN.growColumn(world, blockPos);
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return 20;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }
}

