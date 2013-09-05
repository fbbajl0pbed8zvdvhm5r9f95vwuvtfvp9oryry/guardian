package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;

public class StoneBlock extends Block {
    public StoneBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.COBBLESTONE);
    }
}

