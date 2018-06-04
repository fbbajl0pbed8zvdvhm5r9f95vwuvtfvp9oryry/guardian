package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BubbleColumnBlock extends Block implements Bucketable {
    public static final BooleanProperty DRAG = net.minecraft.state.property.Properties.DRAG;

    public BubbleColumnBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(DRAG, true));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        BlockState blockState2 = world.getBlockState(blockPos.up());
        if (blockState2.isAir()) {
            entity.onBubbleColumnSurfaceCollision(blockState.get(DRAG));
            if (!world.isClient) {
                ServerWorld serverWorld = (ServerWorld)world;

                for (int i = 0; i < 2; i++) {
                    serverWorld.addParticle(
                        ParticleTypes.SPLASH,
                        blockPos.getX() + world.random.nextFloat(),
                        blockPos.getY() + 1,
                        blockPos.getZ() + world.random.nextFloat(),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        1.0
                    );
                    serverWorld.addParticle(
                        ParticleTypes.BUBBLE,
                        blockPos.getX() + world.random.nextFloat(),
                        blockPos.getY() + 1,
                        blockPos.getZ() + world.random.nextFloat(),
                        1,
                        0.0,
                        0.01,
                        0.0,
                        0.2
                    );
                }
            }
        } else {
            entity.onBubbleColumnCollision(blockState.get(DRAG));
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        blockState.set(DRAG, getDrag(world, blockPos.down()));
        growColumn(world, blockPos);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        growColumn(world, blockPos);
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    public static boolean growColumn(WorldAccess worldAccess, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        if (canExistIn(worldAccess, blockPos2)) {
            worldAccess.setBlockState(blockPos2, Blocks.BUBBLE_COLUMN.defaultState().set(DRAG, getDrag(worldAccess, blockPos)), 2);
            return true;
        } else {
            return false;
        }
    }

    public static boolean canExistIn(WorldAccess worldAccess, BlockPos blockPos) {
        return worldAccess.getBlockState(blockPos).getBlock() == Blocks.WATER && worldAccess.getFluidState(blockPos).getLevel() >= 8;
    }

    private static boolean getDrag(BlockView blockView, BlockPos blockPos) {
        Block block = blockView.getBlockState(blockPos).getBlock();
        if (block == Blocks.SOUL_SAND) {
            return false;
        } else {
            return block == Blocks.BUBBLE_COLUMN ? blockView.getBlockState(blockPos).get(DRAG) : true;
        }
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        if (blockState.get(DRAG)) {
            world.addGlobalParticle(ParticleTypes.CURRENT_DOWN, d + 0.5, e + 0.8, f, 0.0, 0.0, 0.0);
            if (random.nextInt(200) == 0) {
                world.playSound(
                    d,
                    e,
                    f,
                    SoundEvents.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_AMBIENT,
                    SoundCategory.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F,
                    0.9F + random.nextFloat() * 0.15F,
                    false
                );
            }
        } else {
            world.addGlobalParticle(ParticleTypes.BUBBLE_COLUMN_UP, d + 0.5, e, f + 0.5, 0.0, 0.04, 0.0);
            world.addGlobalParticle(ParticleTypes.BUBBLE_COLUMN_UP, d + random.nextFloat(), e + random.nextFloat(), f + random.nextFloat(), 0.0, 0.04, 0.0);
            if (random.nextInt(200) == 0) {
                world.playSound(
                    d,
                    e,
                    f,
                    SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT,
                    SoundCategory.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F,
                    0.9F + random.nextFloat() * 0.15F,
                    false
                );
            }
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.WATER.defaultState();
        }

        BlockPos blockPos3 = blockPos.up();
        BlockState blockState3 = worldAccess.getBlockState(blockPos3);
        if (blockState3.getBlock() != Blocks.BUBBLE_COLUMN && canExistIn(worldAccess, blockPos3)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(worldAccess));
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        Block block = worldView.getBlockState(blockPos2).getBlock();
        return block == Blocks.BUBBLE_COLUMN || block == Blocks.MAGMA || block == Blocks.SOUL_SAND;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean canRayTrace() {
        return false;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DRAG);
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
        return Fluids.WATER;
    }
}

