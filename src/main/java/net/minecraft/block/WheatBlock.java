package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WheatBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);
    private static final Box[] SHAPES = new Box[]{
        new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.25, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.375, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.625, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.875, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };

    protected WheatBlock() {
        this.setDefaultState(this.stateDefinition.any().set(this.getAgeProperty(), 0));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(BlockSounds.GRASS);
        this.disableStats();
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.FARMLAND;
    }

    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    public int getMaxAge() {
        return 7;
    }

    protected int getAge(BlockState blockState) {
        return blockState.get(this.getAgeProperty());
    }

    public BlockState setAge(int i) {
        return this.defaultState().set(this.getAgeProperty(), i);
    }

    public boolean isMaxAge(BlockState blockState) {
        return blockState.get(this.getAgeProperty()) >= this.getMaxAge();
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        super.tick(world, blockPos, blockState, random);
        if (world.getRawBrightness(blockPos.up()) >= 9) {
            int i = this.getAge(blockState);
            if (i < this.getMaxAge()) {
                float f = getGrowthSpeed(this, world, blockPos);
                if (random.nextInt((int)(25.0F / f) + 1) == 0) {
                    world.setBlockState(blockPos, this.setAge(i + 1), 2);
                }
            }
        }
    }

    public void growFully(World world, BlockPos blockPos, BlockState blockState) {
        int i = this.getAge(blockState) + this.getRandomAgeIncrease(world);
        int j = this.getMaxAge();
        if (i > j) {
            i = j;
        }

        world.setBlockState(blockPos, this.setAge(i), 2);
    }

    protected int getRandomAgeIncrease(World world) {
        return MathHelper.nextInt(world.random, 2, 5);
    }

    protected static float getGrowthSpeed(Block block, World world, BlockPos blockPos) {
        float f = 1.0F;
        BlockPos blockPos2 = blockPos.down();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                float g = 0.0F;
                BlockState blockState = world.getBlockState(blockPos2.add(i, 0, j));
                if (blockState.getBlock() == Blocks.FARMLAND) {
                    g = 1.0F;
                    if (blockState.get(FarmlandBlock.MOISTURE) > 0) {
                        g = 3.0F;
                    }
                }

                if (i != 0 || j != 0) {
                    g /= 4.0F;
                }

                f += g;
            }
        }

        BlockPos blockPos3 = blockPos.north();
        BlockPos blockPos4 = blockPos.south();
        BlockPos blockPos5 = blockPos.west();
        BlockPos blockPos6 = blockPos.east();
        boolean bl = block == world.getBlockState(blockPos5).getBlock() || block == world.getBlockState(blockPos6).getBlock();
        boolean bl2 = block == world.getBlockState(blockPos3).getBlock() || block == world.getBlockState(blockPos4).getBlock();
        if (bl && bl2) {
            f /= 2.0F;
        } else {
            boolean bl3 = block == world.getBlockState(blockPos5.north()).getBlock()
                || block == world.getBlockState(blockPos6.north()).getBlock()
                || block == world.getBlockState(blockPos6.south()).getBlock()
                || block == world.getBlockState(blockPos5.south()).getBlock();
            if (bl3) {
                f /= 2.0F;
            }
        }

        return f;
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        return (world.getActualLight(blockPos) >= 8 || world.hasSkyAccess(blockPos)) && this.canBePlacedOn(world.getBlockState(blockPos.down()));
    }

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getPlantItem() {
        return Items.WHEAT;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        super.dropItems(world, blockPos, blockState, f, 0);
        if (!world.isClient) {
            int j = this.getAge(blockState);
            if (j >= this.getMaxAge()) {
                int k = 3 + i;

                for (int l = 0; l < k; l++) {
                    if (world.random.nextInt(2 * this.getMaxAge()) <= j) {
                        dropItem(world, blockPos, new ItemStack(this.getSeedItem()));
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return this.isMaxAge(blockState) ? this.getPlantItem() : this.getSeedItem();
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this.getSeedItem());
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return !this.isMaxAge(blockState);
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.growFully(world, blockPos, blockState);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.setAge(i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return this.getAge(blockState);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}

