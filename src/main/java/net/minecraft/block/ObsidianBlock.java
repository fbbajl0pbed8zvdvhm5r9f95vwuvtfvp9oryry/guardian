package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;

public class ObsidianBlock extends Block {
    public ObsidianBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.SPRUCE;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

