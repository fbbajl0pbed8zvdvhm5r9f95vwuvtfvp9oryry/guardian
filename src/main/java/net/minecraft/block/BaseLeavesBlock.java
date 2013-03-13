package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.BlockView;

public class BaseLeavesBlock extends Block {
    protected boolean fancyGraphics;

    protected BaseLeavesBlock(int var1, Material var2, boolean var3) {
        super(var1, var2);
        this.fancyGraphics = var3;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        return !this.fancyGraphics && var6 == this.id ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }
}

