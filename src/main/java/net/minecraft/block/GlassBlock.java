package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class GlassBlock extends TransparentBlock {
    public GlassBlock(int var1, Material var2, boolean var3) {
        super(var1, "glass", var2, var3);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return 0;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

