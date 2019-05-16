package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SoulSandBlock extends Block {
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

    public SoulSandBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        entity.m_28162558(entity.m_94091929().m_17023014(0.4, 1.0, 0.4));
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        BubbleColumnBlock.growColumn(world, blockPos.up(), false);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 20;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    @Override
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return true;
    }
}

