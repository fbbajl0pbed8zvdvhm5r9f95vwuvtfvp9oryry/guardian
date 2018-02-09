package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PotatoesBlock extends WheatBlock {
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.125, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.1875, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.25, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.3125, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.375, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.4375, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5625, 1.0)
    };

    public PotatoesBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getSeedItem() {
        return Items.POTATO;
    }

    @Override
    protected ItemLike getPlantItem() {
        return Items.POTATO;
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        super.dropItems(blockState, world, blockPos, f, i);
        if (!world.isClient) {
            if (this.isMaxAge(blockState) && world.random.nextInt(50) == 0) {
                dropItem(world, blockPos, new ItemStack(Items.POISONOUS_POTATO));
            }
        }
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }
}

