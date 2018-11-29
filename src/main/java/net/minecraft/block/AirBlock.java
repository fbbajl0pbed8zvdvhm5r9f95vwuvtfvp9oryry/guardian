package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class AirBlock extends Block {
    protected AirBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canRayTrace(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isAir(BlockState blockState) {
        return true;
    }
}

