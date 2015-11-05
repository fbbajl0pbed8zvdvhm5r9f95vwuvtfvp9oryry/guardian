package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StemBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);
    public static final DirectionProperty FACING = TorchBlock.FACING;
    private final Block plant;
    protected static final Box[] SHAPES = new Box[]{
        new Box(0.375, 0.0, 0.375, 0.625, 0.125, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.25, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.375, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.5, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.625, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.75, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 0.875, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 1.0, 0.625)
    };

    protected StemBlock(Block block) {
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0).set(FACING, Direction.UP));
        this.plant = block;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(AGE)];
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockState.get(AGE);
        blockState = blockState.set(FACING, Direction.UP);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (worldView.getBlockState(blockPos.offset(direction)).getBlock() == this.plant && i == 7) {
                blockState = blockState.set(FACING, direction);
                break;
            }
        }

        return blockState;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.FARMLAND;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        super.tick(world, blockPos, blockState, random);
        if (world.getRawBrightness(blockPos.up()) >= 9) {
            float f = WheatBlock.getGrowthSpeed(this, world, blockPos);
            if (random.nextInt((int)(25.0F / f) + 1) == 0) {
                int i = blockState.get(AGE);
                if (i < 7) {
                    blockState = blockState.set(AGE, i + 1);
                    world.setBlockState(blockPos, blockState, 2);
                } else {
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        if (world.getBlockState(blockPos.offset(direction)).getBlock() == this.plant) {
                            return;
                        }
                    }

                    blockPos = blockPos.offset(Direction.Plane.HORIZONTAL.pick(random));
                    Block block = world.getBlockState(blockPos.down()).getBlock();
                    if (world.getBlockState(blockPos).getBlock().material == Material.AIR
                        && (block == Blocks.FARMLAND || block == Blocks.DIRT || block == Blocks.GRASS)) {
                        world.setBlockState(blockPos, this.plant.defaultState());
                    }
                }
            }
        }
    }

    public void grow(World world, BlockPos blockPos, BlockState blockState) {
        int i = blockState.get(AGE) + MathHelper.nextInt(world.random, 2, 5);
        world.setBlockState(blockPos, blockState.set(AGE, Math.min(7, i)), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        if (blockState.getBlock() != this) {
            return super.getColor(blockState);
        }

        int i = blockState.get(AGE);
        int j = i * 32;
        int k = 255 - i * 8;
        int l = i * 4;
        return j << 16 | k << 8 | l;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return this.getColor(worldView.getBlockState(blockPos));
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        super.dropItems(world, blockPos, blockState, f, i);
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

    protected Item getSeedsItem() {
        if (this.plant == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.plant == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : null;
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return null;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        Item item = this.getSeedsItem();
        return item == null ? null : new ItemStack(item);
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) != 7;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.grow(world, blockPos, blockState);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE, FACING);
    }
}

