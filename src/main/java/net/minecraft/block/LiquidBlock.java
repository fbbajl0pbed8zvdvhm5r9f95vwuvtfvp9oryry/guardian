package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class LiquidBlock extends Block implements Bucketable {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 15);
    public static final VoxelShape FULL_LIQUID_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.8888889F, 1.0);
    protected final Fluid liquid;

    protected LiquidBlock(Fluid fluid, Block.Properties properties) {
        super(properties);
        this.liquid = fluid;
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.liquid.randomTick(world, blockPos, this.getFluidState(blockState), random);
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return 3;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return this.liquid != Fluids.WATER;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        int i = blockState.get(LEVEL);
        return i >= 8 ? this.liquid.createState(8, true, false) : this.liquid.createState(8 - i, false, i == 0);
    }

    public static int getLiquidState(FluidState fluidState) {
        return fluidState.isFalling() ? 0 : 8 - fluidState.getLevel() + (fluidState.isSource() ? 8 : 0);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldNotRender(BlockState blockState, BlockState blockState2, Direction direction) {
        return blockState2.getFluidState().getFluid() == this.liquid ? true : super.hasAmbientOcclusion(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        BlockState blockState2 = blockView.getBlockState(blockPos.up());
        return blockState2.getFluidState().getFluid() == this.liquid ? VoxelShapes.block() : FULL_LIQUID_SHAPE;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return vec3d.add(world.getBlockState(blockPos).getFluidState().m_00507738(world, blockPos));
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        if (blockState2.getBlock() == Blocks.BUBBLE_COLUMN) {
            boolean bl = blockState2.get(BubbleColumnBlock.DRAG);
            entity.onBubbleColumnSurfaceCollision(bl);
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
        }
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return this.liquid.getTickRate(worldAccess);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        int i = blockLightView.getLightColor(blockPos, 0);
        int j = blockLightView.getLightColor(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (this.checkSpreadCollisions(world, blockPos, blockState)) {
                world.scheduleTick(blockPos, this, this.getTickRate(world));
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (this.checkSpreadCollisions(world, blockPos, blockState)) {
            world.scheduleTick(blockPos, this, this.getTickRate(world));
        }
    }

    public boolean checkSpreadCollisions(World world, BlockPos blockPos, BlockState blockState) {
        if (this.liquid == Fluids.WATER) {
            boolean bl = false;

            for (Direction direction : Direction.values()) {
                if (direction != Direction.DOWN && world.getBlockState(blockPos.offset(direction)).getFluidState().getFluid() == Fluids.EMPTY) {
                    bl = true;
                    break;
                }
            }

            if (bl) {
                FluidState fluidState = this.getFluidState(blockState);
                if (fluidState.isFalling()) {
                    world.setBlockState(blockPos, Blocks.OBSIDIAN.defaultState());
                    this.fizz(world, blockPos);
                    return false;
                }

                if (fluidState.getLevel() >= 4) {
                    world.setBlockState(blockPos, Blocks.COBBLESTONE.defaultState());
                    this.fizz(world, blockPos);
                    return false;
                }
            }
        }

        return true;
    }

    protected void fizz(WorldAccess worldAccess, BlockPos blockPos) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        worldAccess.playSound(
            null,
            blockPos,
            SoundEvents.BLOCK_LAVA_EXTINGUISH,
            SoundCategory.BLOCKS,
            0.5F,
            2.6F + (worldAccess.getRandom().nextFloat() - worldAccess.getRandom().nextFloat()) * 0.8F
        );

        for (int i = 0; i < 8; i++) {
            worldAccess.addParticle(ParticleTypes.LARGE_SMOKE, d + Math.random(), e + 1.2, f + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(LEVEL) == 0) {
            worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
            return this.liquid;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        FluidState fluidState = this.getFluidState(blockState);
        int i = this.getTickRate(world);
        if (!fluidState.isFalling()) {
            FluidState fluidState2 = fluidState.m_59516251(world, blockPos);
            if (this.liquid == Fluids.WATER
                && !fluidState.isSource()
                && !fluidState2.isSource()
                && fluidState2.getLevel() > fluidState.getLevel()
                && random.nextInt(4) != 0) {
                i *= 4;
            }

            if (fluidState2.isEmpty()) {
                fluidState = fluidState2;
                world.removeBlock(blockPos);
            } else if (!fluidState2.equals(fluidState)) {
                fluidState = fluidState2;
                BlockState blockState2 = blockState.set(LEVEL, getLiquidState(fluidState));
                world.setBlockState(blockPos, blockState2, 2);
                world.scheduleTick(blockPos, this, i);
                world.updateNeighbors(blockPos, this);
            }
        }

        fluidState.m_75674090(world, blockPos);
    }
}

