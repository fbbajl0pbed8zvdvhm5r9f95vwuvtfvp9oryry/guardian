package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 2);
    protected static final Box[] EAST_SHAPE = new Box[]{
        new Box(0.6875, 0.4375, 0.375, 0.9375, 0.75, 0.625),
        new Box(0.5625, 0.3125, 0.3125, 0.9375, 0.75, 0.6875),
        new Box(0.4375, 0.1875, 0.25, 0.9375, 0.75, 0.75)
    };
    protected static final Box[] WEST_SHAPE = new Box[]{
        new Box(0.0625, 0.4375, 0.375, 0.3125, 0.75, 0.625),
        new Box(0.0625, 0.3125, 0.3125, 0.4375, 0.75, 0.6875),
        new Box(0.0625, 0.1875, 0.25, 0.5625, 0.75, 0.75)
    };
    protected static final Box[] NORTH_SHAPE = new Box[]{
        new Box(0.375, 0.4375, 0.0625, 0.625, 0.75, 0.3125),
        new Box(0.3125, 0.3125, 0.0625, 0.6875, 0.75, 0.4375),
        new Box(0.25, 0.1875, 0.0625, 0.75, 0.75, 0.5625)
    };
    protected static final Box[] SOUTH_SHAPE = new Box[]{
        new Box(0.375, 0.4375, 0.6875, 0.625, 0.75, 0.9375),
        new Box(0.3125, 0.3125, 0.5625, 0.6875, 0.75, 0.9375),
        new Box(0.25, 0.1875, 0.4375, 0.75, 0.75, 0.9375)
    };

    public CocoaBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(AGE, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!this.isSupported(world, blockPos, blockState)) {
            this.breakCocao(world, blockPos, blockState);
        } else if (world.random.nextInt(5) == 0) {
            int i = blockState.get(AGE);
            if (i < 2) {
                world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
            }
        }
    }

    public boolean isSupported(World world, BlockPos blockPos, BlockState blockState) {
        blockPos = blockPos.offset(blockState.get(FACING));
        BlockState blockState2 = world.getBlockState(blockPos);
        return blockState2.getBlock() == Blocks.LOG && blockState2.get(LogBlock.VARIANT) == PlanksBlock.Variant.JUNGLE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockState.get(AGE);
        switch ((Direction)blockState.get(FACING)) {
            case SOUTH:
                return SOUTH_SHAPE[i];
            case NORTH:
            default:
                return NORTH_SHAPE[i];
            case WEST:
                return WEST_SHAPE[i];
            case EAST:
                return EAST_SHAPE[i];
        }
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        Direction direction = Direction.byRotation(livingEntity.yaw);
        world.setBlockState(blockPos, blockState.set(FACING, direction), 2);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (!direction.getAxis().isHorizontal()) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction.getOpposite()).set(AGE, 0);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.isSupported(world, blockPos, blockState)) {
            this.breakCocao(world, blockPos, blockState);
        }
    }

    private void breakCocao(World world, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
        this.dropItems(world, blockPos, blockState, 0);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        int j = blockState.get(AGE);
        int k = 1;
        if (j >= 2) {
            k = 3;
        }

        for (int l = 0; l < k; l++) {
            dropItem(world, blockPos, new ItemStack(Items.DYE, 1, DyeColor.BROWN.getMetadata()));
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.DYE, 1, DyeColor.BROWN.getMetadata());
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) < 2;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, blockState.set(AGE, blockState.get(AGE) + 1), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i)).set(AGE, (i & 15) >> 2);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        return i | blockState.get(AGE) << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, AGE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

