package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class GlowstoneBlock extends Block {
    public GlowstoneBlock(Material var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return MathHelper.clamp(this.getBaseDropCount(var2) + var2.nextInt(var1 + 1), 1, 4);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 2 + var1.nextInt(3);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.GLOWSTONE_DUST;
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.SAND;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

