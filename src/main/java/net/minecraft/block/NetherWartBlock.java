package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class NetherWartBlock extends PlantBlock {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);
    private static final Box[] SHAPES = new Box[]{
        new Box(0.0, 0.0, 0.0, 1.0, 0.3125, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.6875, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.875, 1.0)
    };

    protected NetherWartBlock() {
        super(Material.PLANT, MapColor.RED);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(AGE)];
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.SOUL_SAND;
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        return this.canBePlacedOn(world.getBlockState(blockPos.down()));
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        int i = blockState.get(AGE);
        if (i < 3 && random.nextInt(10) == 0) {
            blockState = blockState.set(AGE, i + 1);
            world.setBlockState(blockPos, blockState, 2);
        }

        super.tick(world, blockPos, blockState, random);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient) {
            int j = 1;
            if (blockState.get(AGE) >= 3) {
                j = 2 + world.random.nextInt(3);
                if (i > 0) {
                    j += world.random.nextInt(i + 1);
                }
            }

            for (int k = 0; k < j; k++) {
                dropItem(world, blockPos, new ItemStack(Items.NETHER_WART));
            }
        }
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.NETHER_WART);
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
        return new StateDefinition(this, AGE);
    }
}

