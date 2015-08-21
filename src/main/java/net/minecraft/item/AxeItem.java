package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;

public class AxeItem extends ToolItem {
    private static final Set<Block> EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.PLANKS, Blocks.BOOKSHELF, Blocks.LOG, Blocks.LOG2, Blocks.CHEST, Blocks.PUMPKIN, Blocks.LIT_PUMPKIN, Blocks.MELON_BLOCK, Blocks.LADDER
    );

    protected AxeItem(Item.Tier tier) {
        super(7.0F, -3.15F, tier, EFFECTIVE_BLOCKS);
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, Block block) {
        return block.getMaterial() != Material.WOOD && block.getMaterial() != Material.PLANT && block.getMaterial() != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(itemStack, block)
            : this.miningSpeed;
    }
}

