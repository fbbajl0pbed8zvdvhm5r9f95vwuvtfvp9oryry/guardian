package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.LootContext;

public class LiquidBlock extends Block implements Bucketable {
    public static final IntegerProperty LEVEL = net.minecraft.state.property.Properties.LEVEL_15;
    protected final FlowingFluid liquid;
    private final List<FluidState> fluidStates;
    private final Map<BlockState, VoxelShape> shapes = Maps.newIdentityHashMap();

    protected LiquidBlock(FlowingFluid flowingFluid, Block.Properties properties) {
        super(properties);
        this.liquid = flowingFluid;
        this.fluidStates = Lists.newArrayList();
        this.fluidStates.add(flowingFluid.asSource(false));

        for (int i = 1; i < 8; i++) {
            this.fluidStates.add(flowingFluid.asFlowing(8 - i, false));
        }

        this.fluidStates.add(flowingFluid.asFlowing(8, true));
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        world.getFluidState(blockPos).randomTick(world, blockPos, random);
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return !this.liquid.is(FluidTags.LAVA);
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        int i = blockState.get(LEVEL);
        return this.fluidStates.get(Math.min(i, 8));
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
        return blockState2.getFluidState().getFluid().is(this.liquid) ? true : super.hasAmbientOcclusion(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        FluidState fluidState = blockView.getFluidState(blockPos.up());
        return fluidState.getFluid().is(this.liquid) ? VoxelShapes.block() : this.shapes.computeIfAbsent(blockState, blockStatex -> {
            FluidState fluidStatex = blockStatex.getFluidState();
            return VoxelShapes.block(0.0, 0.0, 0.0, 1.0, fluidStatex.getHeight(), 1.0);
        });
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        return Collections.emptyList();
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return this.liquid.getTickRate(worldView);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (this.checkSpreadCollisions(world, blockPos, blockState)) {
            world.getFluidTicks().scheduleTick(blockPos, blockState.getFluidState().getFluid(), this.getTickRate(world));
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.getFluidState().isSource() || blockState2.getFluidState().isSource()) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, blockState.getFluidState().getFluid(), this.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (this.checkSpreadCollisions(world, blockPos, blockState)) {
            world.getFluidTicks().scheduleTick(blockPos, blockState.getFluidState().getFluid(), this.getTickRate(world));
        }
    }

    public boolean checkSpreadCollisions(World world, BlockPos blockPos, BlockState blockState) {
        if (this.liquid.is(FluidTags.LAVA)) {
            boolean bl = false;

            for (Direction direction : Direction.values()) {
                if (direction != Direction.DOWN && world.getFluidState(blockPos.offset(direction)).is(FluidTags.WATER)) {
                    bl = true;
                    break;
                }
            }

            if (bl) {
                FluidState fluidState = world.getFluidState(blockPos);
                if (fluidState.isSource()) {
                    world.setBlockState(blockPos, Blocks.OBSIDIAN.defaultState());
                    this.fizz(world, blockPos);
                    return false;
                }

                if (fluidState.getHeight() >= 0.44444445F) {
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
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(LEVEL) == 0) {
            worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
            return this.liquid;
        } else {
            return Fluids.EMPTY;
        }
    }
}

