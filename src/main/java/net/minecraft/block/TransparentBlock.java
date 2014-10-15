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
    private boolean culling;

    protected TransparentBlock(Material var1, boolean var2) {
        this(var1, var2, var1.getColor());
    }

    protected TransparentBlock(Material var1, boolean var2, MapColor var3) {
        super(var1, var3);
        this.culling = var2;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        BlockState var4 = var1.getBlockState(var2);
        Block var5 = var4.getBlock();
        if (this == Blocks.GLASS || this == Blocks.STAINED_GLASS) {
            if (var1.getBlockState(var2.offset(var3.getOpposite())) != var4) {
                return true;
            }

            if (var5 == this) {
                return false;
            }
        }

        return !this.culling && var5 == this ? false : super.shouldRenderFace(var1, var2, var3);
    }
}

