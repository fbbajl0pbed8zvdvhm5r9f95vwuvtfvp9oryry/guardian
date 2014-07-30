package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;

public class AxeItem extends ToolItem {
    private static final Set EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.CHEST, Blocks.PUMPKIN, Blocks.LIT_PUMPKIN, Blocks.MELON_BLOCK, Blocks.LADDER
    );

    protected AxeItem(Item__Tier var1) {
        super(3.0F, var1, EFFECTIVE_BLOCKS);
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        return var2.getMaterial() != Material.WOOD && var2.getMaterial() != Material.PLANT && var2.getMaterial() != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(var1, var2)
            : this.miningSpeed;
    }
}

