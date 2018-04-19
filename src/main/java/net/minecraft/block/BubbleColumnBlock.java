package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BubbleColumnBlock extends Block {
    public static final BooleanProperty DRAG = BooleanProperty.of("drag");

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
        return Fluids.EMPTY.createState(8, false, true);
    }

    public static boolean growColumn(WorldAccess worldAccess, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState = worldAccess.getBlockState(blockPos2);
        if (blockState.getBlock() == Blocks.WATER && m_27125595(worldAccess, blockPos2)) {
            worldAccess.setBlockState(blockPos2, Blocks.BUBBLE_COLUMN.defaultState().set(DRAG, getDrag(worldAccess, blockPos)), 2);
            return true;
        } else {
            return false;
        }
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
            world.addGlobalParticle(ParticleTypes.CURRENT_DOWN, d + 0.3, e + 0.8, f + 0.3, 0.0, 0.0, 0.0);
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

        Block block = worldAccess.getBlockState(blockPos.up()).getBlock();
        if (block != Blocks.BUBBLE_COLUMN) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(worldAccess));
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.EMPTY, Fluids.EMPTY.getTickRate(worldAccess));
        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        Block block = worldView.getBlockState(blockPos2).getBlock();
        return (block == Blocks.BUBBLE_COLUMN || block == Blocks.MAGMA || block == Blocks.SOUL_SAND) && m_27125595(worldView, blockPos);
    }

    private static boolean m_27125595(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.north();
        BlockPos blockPos3 = blockPos.south();
        BlockPos blockPos4 = blockPos.west();
        BlockPos blockPos5 = blockPos.east();
        BlockPos[] blockPoss = new BlockPos[]{blockPos2, blockPos3, blockPos4, blockPos5};
        boolean bl = false;

        for (BlockPos blockPos6 : blockPoss) {
            if (blockView.getBlockState(blockPos6).isAir()) {
                return false;
            }

            if (blockView.getBlockState(blockPos6).getBlock() == Blocks.WATER) {
                bl = true;
            }
        }

        return bl;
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, DRAG);
    }
}

