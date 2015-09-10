package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class TranslucentBlock extends Block {
    protected boolean culling;

    protected TranslucentBlock(Material material, boolean bl) {
        super(material);
        this.culling = bl;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return !this.culling && worldView.getBlockState(blockPos.offset(direction)).getBlock() == this
            ? false
            : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }
}

