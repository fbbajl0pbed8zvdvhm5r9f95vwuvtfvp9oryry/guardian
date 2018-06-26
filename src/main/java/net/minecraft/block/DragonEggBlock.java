package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DragonEggBlock extends FallingBlock {
    protected static final VoxelShape SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public DragonEggBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        this.tryTeleport(blockState, world, blockPos);
        return true;
    }

    @Override
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.tryTeleport(blockState, world, blockPos);
    }

    private void tryTeleport(BlockState blockState, World world, BlockPos blockPos) {
        for (int i = 0; i < 1000; i++) {
            BlockPos blockPos2 = blockPos.add(
                world.random.nextInt(16) - world.random.nextInt(16),
                world.random.nextInt(8) - world.random.nextInt(8),
                world.random.nextInt(16) - world.random.nextInt(16)
            );
            if (world.getBlockState(blockPos2).isAir()) {
                if (world.isClient) {
                    for (int j = 0; j < 128; j++) {
                        double d = world.random.nextDouble();
                        float f = (world.random.nextFloat() - 0.5F) * 0.2F;
                        float g = (world.random.nextFloat() - 0.5F) * 0.2F;
                        float h = (world.random.nextFloat() - 0.5F) * 0.2F;
                        double e = blockPos2.getX() + (blockPos.getX() - blockPos2.getX()) * d + (world.random.nextDouble() - 0.5) + 0.5;
                        double k = blockPos2.getY() + (blockPos.getY() - blockPos2.getY()) * d + world.random.nextDouble() - 0.5;
                        double l = blockPos2.getZ() + (blockPos.getZ() - blockPos2.getZ()) * d + (world.random.nextDouble() - 0.5) + 0.5;
                        world.addParticle(ParticleTypes.PORTAL, e, k, l, f, g, h);
                    }
                } else {
                    world.setBlockState(blockPos2, blockState, 2);
                    world.removeBlock(blockPos);
                }

                return;
            }
        }
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 5;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

