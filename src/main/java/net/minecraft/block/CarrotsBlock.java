package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class CarrotsBlock extends WheatBlock {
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

    public CarrotsBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getSeedItem() {
        return Items.CARROT;
    }

    @Override
    protected ItemLike getPlantItem() {
        return Items.CARROT;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }
}

