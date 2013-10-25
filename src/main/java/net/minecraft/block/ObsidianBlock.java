package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;

public class ObsidianBlock extends StoneBlock {
    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.OBSIDIAN);
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return MaterialColor.SPRUCE;
    }
}

