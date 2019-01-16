package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class BaseCoralFanBlock extends BaseCoralPlantTypeBlock {
    private static final VoxelShape SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);

    protected BaseCoralFanBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }
}

