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
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0);
    protected static final Box SHAPE_ABOVE = new Box(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);

    protected FarmlandBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(MOISTURE, 0));
        this.setTicksRandomly(true);
        this.setOpacity(255);
        this.useNeighborLight = true;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.getOutlineShape(world, blockPos)) {
            setDirt(world, blockPos);
        }

        int i = blockState.get(MOISTURE);
        if (!isNearWater(world, blockPos) && !world.isRaining(blockPos.up())) {
            if (i > 0) {
                world.setBlockState(blockPos, blockState.set(MOISTURE, i - 1), 2);
            } else if (!isUnderCrop(world, blockPos)) {
                setDirt(world, blockPos);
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
            setDirt(world, blockPos);
        }

        super.onFallenOn(world, blockPos, entity, f);
    }

    protected static void setDirt(World world, BlockPos blockPos) {
        world.setBlockState(blockPos, Blocks.DIRT.defaultState());
        pushEntitiesUp(world, blockPos);
    }

    public static void pushEntitiesUp(World world, BlockPos blockPos) {
        Box box = SHAPE_ABOVE.move(blockPos);

        for (Entity entity : world.getEntities(null, box)) {
            double d = Math.min(box.maxY - box.minY, box.maxY - entity.getShape().minY);
            entity.teleport(entity.x, entity.y + d + 0.001, entity.z);
        }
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
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.UP && !blockState.getOutlineShape(world, blockPos)) {
            world.scheduleTick(blockPos, this, 1);
        }

        return super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.up());
        return !blockState2.getMaterial().isSolid() || blockState2.getBlock() instanceof FenceGateBlock;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return !this.defaultState().getOutlineShape(blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            ? Blocks.DIRT.defaultState()
            : super.getPlacementState(blockPlaceContext);
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Item.byBlock(Blocks.DIRT);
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

