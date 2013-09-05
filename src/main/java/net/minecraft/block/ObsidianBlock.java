package net.minecraft.block;

import java.util.Random;
import net.minecraft.item.Item;

public class ObsidianBlock extends StoneBlock {
    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }
}

