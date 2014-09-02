package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class BaseLeavesBlock extends Block {
    protected boolean fancyGraphics;

    protected BaseLeavesBlock(Material var1, boolean var2) {
        super(var1);
        this.fancyGraphics = var2;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return !this.fancyGraphics && var1.getBlockState(var2).getBlock() == this ? false : super.isSideInvisible(var1, var2, var3);
    }
}

