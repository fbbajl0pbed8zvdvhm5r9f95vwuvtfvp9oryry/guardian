package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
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
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        return !this.culling && worldView.getBlockState(blockPos).getBlock() == this ? false : super.shouldRenderFace(worldView, blockPos, direction);
    }
}

