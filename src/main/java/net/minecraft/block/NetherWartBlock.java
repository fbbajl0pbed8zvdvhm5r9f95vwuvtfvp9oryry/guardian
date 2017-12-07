package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class NetherWartBlock extends PlantBlock {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.3125, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.6875, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.875, 1.0)
    };

    protected NetherWartBlock() {
        super(Material.PLANT, MapColor.RED);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(AGE)];
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.getBlock() == Blocks.SOUL_SAND;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        int i = blockState.get(AGE);
        if (i < 3 && random.nextInt(10) == 0) {
            blockState = blockState.set(AGE, i + 1);
            world.setBlockState(blockPos, blockState, 2);
        }

        super.tick(blockState, world, blockPos, random);
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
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

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.NETHER_WART);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}

