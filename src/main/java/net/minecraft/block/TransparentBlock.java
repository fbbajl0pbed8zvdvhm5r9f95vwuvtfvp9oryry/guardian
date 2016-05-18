package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class TransparentBlock extends Block {
    private final boolean culling;

    protected TransparentBlock(Material material, boolean bl) {
        this(material, bl, material.getColor());
    }

    protected TransparentBlock(Material material, boolean bl, MapColor mapColor) {
        super(material, mapColor);
        this.culling = bl;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        Block block = blockState2.getBlock();
        if (this == Blocks.GLASS || this == Blocks.STAINED_GLASS) {
            if (blockState != blockState2) {
                return true;
            }

            if (block == this) {
                return false;
            }
        }

        return !this.culling && block == this ? false : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }
}

