package net.minecraft.item;

import net.minecraft.block.Block;

public class ShovelItem extends ToolItem {
    private static Block[] EFFECTIVE_BLOCKS = new Block[]{
        Block.GRASS, Block.DIRT, Block.SAND, Block.GRAVEL, Block.SNOW_LAYER, Block.SNOW, Block.CLAY, Block.FARMLAND, Block.SOUL_SAND, Block.MYCELIUM
    };

    public ShovelItem(int var1, Item__Tier var2) {
        super(var1, 1.0F, var2, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(Block var1) {
        return var1 == Block.SNOW_LAYER ? true : var1 == Block.SNOW;
    }
}

