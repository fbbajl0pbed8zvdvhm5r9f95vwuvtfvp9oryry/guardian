package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class ClayBlock extends Block {
    public ClayBlock() {
        super(Material.CLAY);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.CLAY_BALL;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 4;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

