package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Direction;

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
    public boolean shouldNotRender(BlockState blockState, @Nullable BlockState blockState2, @Nullable Direction direction) {
        return blockState2 != null && !this.culling && blockState2.getBlock() == this ? true : super.shouldNotRender(blockState, blockState2, direction);
    }
}

