package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;

public class AxeItem extends ToolItem {
    private static Block[] EFFECTIVE_BLOCKS = new Block[]{
        Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.CHEST, Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB, Blocks.PUMPKIN, Blocks.LIT_PUMPKIN
    };

    protected AxeItem(Item__Tier var1) {
        super(3.0F, var1, EFFECTIVE_BLOCKS);
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        return var2 == null || var2.material != Material.WOOD && var2.material != Material.PLANT && var2.material != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(var1, var2)
            : this.miningSpeed;
    }
}

