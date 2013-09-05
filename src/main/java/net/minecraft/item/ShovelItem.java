package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public class ShovelItem extends ToolItem {
    private static Block[] EFFECTIVE_BLOCKS = new Block[]{
        Blocks.GRASS, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL, Blocks.SNOW_LAYER, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM
    };

    public ShovelItem(Item__Tier var1) {
        super(1.0F, var1, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(Block var1) {
        return var1 == Blocks.SNOW_LAYER ? true : var1 == Blocks.SNOW;
    }
}

