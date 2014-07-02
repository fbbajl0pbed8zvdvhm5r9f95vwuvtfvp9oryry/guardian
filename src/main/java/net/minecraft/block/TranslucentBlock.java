package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class TranslucentBlock extends Block {
    protected boolean culling;

    protected TranslucentBlock(Material var1, boolean var2) {
        super(var1);
        this.culling = var2;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        Block var4 = var1.getBlockState(var2).getBlock();
        return !this.culling && var4 == this ? false : super.shouldRenderFace(var1, var2, var3);
    }
}

