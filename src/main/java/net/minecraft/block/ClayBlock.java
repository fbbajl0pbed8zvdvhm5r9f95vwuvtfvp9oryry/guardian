package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;

public class ClayBlock extends Block {
    public ClayBlock(int var1, int var2) {
        super(var1, var2, Material.CLAY);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.CLAY.id;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 4;
    }
}

