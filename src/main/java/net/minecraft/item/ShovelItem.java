package net.minecraft.item;

import net.minecraft.block.Block;

public class ShovelItem extends ToolItem {
    private static Block[] field_4396 = new Block[]{
        Block.GRASS_BLOCK,
        Block.DIRT,
        Block.SAND_BLOCK,
        Block.GRAVEL_BLOCK,
        Block.SNOW_LAYER,
        Block.SNOW_BLOCK,
        Block.CLAY,
        Block.FARMLAND,
        Block.SOULSAND,
        Block.MYCELIUM
    };

    public ShovelItem(int var1, ToolMaterial var2) {
        super(var1, 1.0F, var2, field_4396);
    }

    @Override
    public boolean isEffectiveOn(Block var1) {
        return var1 == Block.SNOW_LAYER ? true : var1 == Block.SNOW_BLOCK;
    }
}

