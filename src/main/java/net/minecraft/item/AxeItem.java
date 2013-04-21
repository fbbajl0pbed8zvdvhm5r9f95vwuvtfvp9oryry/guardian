package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class AxeItem extends ToolItem {
    private static Block[] EFFECTIVE_BLOCKS = new Block[]{
        Block.PLANKS, Block.BOOKSHELF, Block.LOG, Block.CHEST, Block.DOUBLE_STONE_SLAB, Block.STONE_SLAB, Block.PUMPKIN, Block.LIT_PUMPKIN
    };

    protected AxeItem(int var1, Item__Tier var2) {
        super(var1, 3.0F, var2, EFFECTIVE_BLOCKS);
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        return var2 == null || var2.material != Material.WOOD && var2.material != Material.PLANT && var2.material != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(var1, var2)
            : this.miningSpeed;
    }
}

