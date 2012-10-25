package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class AxeItem extends ToolItem {
    private static Block[] field_4207 = new Block[]{
        Block.PLANKS, Block.BOOKSHELF, Block.LOG, Block.field_407, Block.DOUBLE_STONE_SLAB, Block.STONE_SLAB, Block.PUMPKIN, Block.JACK_O_LANTERN
    };

    protected AxeItem(int var1, ToolMaterial var2) {
        super(var1, 3, var2, field_4207);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        return var2 == null || var2.material != Material.WOOD && var2.material != Material.PLANT && var2.material != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeedMultiplier(var1, var2)
            : this.miningSpeed;
    }
}

