package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    public static final IntegerProperty MOISTURE = net.minecraft.state.property.Properties.MOISTURE;
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

    protected FarmlandBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(MOISTURE, 0));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.UP && !blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.up());
        return !blockState2.getMaterial().isSolid() || blockState2.getBlock() instanceof FenceGateBlock;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return !this.defaultState().canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            ? Blocks.DIRT.defaultState()
            : super.getPlacementState(blockPlaceContext);
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockView.getMaxLight();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            setDirt(blockState, world, blockPos);
        } else {
            int i = blockState.get(MOISTURE);
            if (!isNearWater(world, blockPos) && !world.isRaining(blockPos.up())) {
                if (i > 0) {
                    world.setBlockState(blockPos, blockState.set(MOISTURE, i - 1), 2);
                } else if (!isUnderCrop(world, blockPos)) {
                    setDirt(blockState, world, blockPos);
                }
            } else if (i < 7) {
                world.setBlockState(blockPos, blockState.set(MOISTURE, 7), 2);
            }
        }
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        if (!world.isClient
            && world.random.nextFloat() < f - 0.5F
            && entity instanceof LivingEntity
            && (entity instanceof PlayerEntity || world.getGameRules().getBoolean("mobGriefing"))
            && entity.width * entity.width * entity.height > 0.512F) {
            setDirt(world.getBlockState(blockPos), world, blockPos);
        }

        super.onFallenOn(world, blockPos, entity, f);
    }

    protected static void setDirt(BlockState blockState, World world, BlockPos blockPos) {
        world.setBlockState(blockPos, pushEntitiesUp(blockState, Blocks.DIRT.defaultState(), world, blockPos));
    }

    private static boolean isUnderCrop(BlockView blockView, BlockPos blockPos) {
        Block block = blockView.getBlockState(blockPos.up()).getBlock();
        return block instanceof WheatBlock || block instanceof StemBlock || block instanceof AttachedPlantStem;
    }

    private static boolean isNearWater(WorldView worldView, BlockPos blockPos) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-4, 0, -4), blockPos.add(4, 1, 4))) {
            if (worldView.getFluidState(mutable).is(FluidTags.WATER)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.DIRT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOISTURE);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

