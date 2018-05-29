package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class StemBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_7;
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.125, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.25, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.375, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.5, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.625, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.75, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.875, 0.625),
        VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 1.0, 0.625)
    };
    private final GrowableBlock plant;

    protected StemBlock(GrowableBlock growableBlock, Block.Properties properties) {
        super(properties);
        this.plant = growableBlock;
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(AGE)];
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.getBlock() == Blocks.FARMLAND;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.tick(blockState, world, blockPos, random);
        if (world.getLight(blockPos.up(), 0) >= 9) {
            float f = WheatBlock.getGrowthSpeed(this, world, blockPos);
            if (random.nextInt((int)(25.0F / f) + 1) == 0) {
                int i = blockState.get(AGE);
                if (i < 7) {
                    blockState = blockState.set(AGE, i + 1);
                    world.setBlockState(blockPos, blockState, 2);
                } else {
                    Direction direction = Direction.Plane.HORIZONTAL.pick(random);
                    BlockPos blockPos2 = blockPos.offset(direction);
                    Block block = world.getBlockState(blockPos2.down()).getBlock();
                    if (world.getBlockState(blockPos2).isAir()
                        && (
                            block == Blocks.FARMLAND
                                || block == Blocks.DIRT
                                || block == Blocks.COARSE_DIRT
                                || block == Blocks.PODZOL
                                || block == Blocks.GRASS_BLOCK
                        )) {
                        world.setBlockState(blockPos2, this.plant.defaultState());
                        world.setBlockState(blockPos, this.plant.getAttachedPlantStem().defaultState().set(HorizontalFacingBlock.FACING, direction));
                    }
                }
            }
        }
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        super.dropItems(blockState, world, blockPos, f, i);
        if (!world.isClient) {
            Item item = this.getSeedsItem();
            if (item != null) {
                int j = blockState.get(AGE);

                for (int k = 0; k < 3; k++) {
                    if (world.random.nextInt(15) <= j) {
                        dropItem(world, blockPos, new ItemStack(item));
                    }
                }
            }
        }
    }

    @Nullable
    protected Item getSeedsItem() {
        if (this.plant == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.plant == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : null;
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        Item item = this.getSeedsItem();
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) != 7;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        int i = Math.min(7, blockState.get(AGE) + MathHelper.nextInt(world.random, 2, 5));
        BlockState blockState2 = blockState.set(AGE, i);
        world.setBlockState(blockPos, blockState2, 2);
        if (i == 7) {
            blockState2.tick(world, blockPos, world.random);
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public GrowableBlock getPlant() {
        return this.plant;
    }
}

