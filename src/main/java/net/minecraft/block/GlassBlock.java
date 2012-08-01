package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class GlassBlock extends TransparentBlock {
    public GlassBlock(int var1, int var2, Material var3, boolean var4) {
        super(var1, var2, var3, var4);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 0;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }
}

