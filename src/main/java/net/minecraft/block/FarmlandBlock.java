package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0);
    protected static final Box SHAPE_ABOVE = new Box(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);

    protected FarmlandBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(MOISTURE, 0));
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
        }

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

    private static boolean isUnderCrop(World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.up()).getBlock();
        return block instanceof WheatBlock || block instanceof StemBlock || block instanceof AttachedPlantStem;
    }

    private static boolean isNearWater(World world, BlockPos blockPos) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-4, 0, -4), blockPos.add(4, 1, 4))) {
            if (world.getBlockState(mutable).getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.UP && !blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.scheduleTick(blockPos, this, 1);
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
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.DIRT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, MOISTURE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

