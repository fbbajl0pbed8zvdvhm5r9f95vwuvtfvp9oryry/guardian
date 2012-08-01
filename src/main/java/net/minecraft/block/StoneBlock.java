package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class StoneBlock extends Block {
    public StoneBlock(int var1, int var2) {
        super(var1, var2, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.COBBLESTONE.id;
    }
}

