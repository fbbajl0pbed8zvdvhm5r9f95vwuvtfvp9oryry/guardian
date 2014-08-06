package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;

public class PickaxeItem extends ToolItem {
    private static final Set EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.ACTIVATOR_RAIL,
        Blocks.COAL_ORE,
        Blocks.COBBLESTONE,
        Blocks.DETECTOR_RAIL,
        Blocks.DIAMOND_BLOCK,
        Blocks.DIAMOND_ORE,
        Blocks.DOUBLE_STONE_SLAB,
        Blocks.POWERED_RAIL,
        Blocks.GOLD_BLOCK,
        Blocks.GOLD_ORE,
        Blocks.ICE,
        Blocks.IRON_BLOCK,
        Blocks.IRON_ORE,
        Blocks.LAPIS_BLOCK,
        Blocks.LAPIS_ORE,
        Blocks.LIT_REDSTONE_ORE,
        Blocks.MOSSY_COBBLESTONE,
        Blocks.NETHERRACK,
        Blocks.PACKED_ICE,
        Blocks.RAIL,
        Blocks.REDSTONE_ORE,
        Blocks.SANDSTONE,
        Blocks.RED_SANDSTONE,
        Blocks.STONE,
        Blocks.STONE_SLAB
    );

    protected PickaxeItem(Item__Tier var1) {
        super(2.0F, var1, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(Block var1) {
        if (var1 == Blocks.OBSIDIAN) {
            return this.tier.getLevel() == 3;
        }

        if (var1 == Blocks.DIAMOND_BLOCK || var1 == Blocks.DIAMOND_ORE) {
            return this.tier.getLevel() >= 2;
        }

        if (var1 == Blocks.EMERALD_ORE || var1 == Blocks.EMERALD_BLOCK) {
            return this.tier.getLevel() >= 2;
        }

        if (var1 == Blocks.GOLD_BLOCK || var1 == Blocks.GOLD_ORE) {
            return this.tier.getLevel() >= 2;
        }

        if (var1 == Blocks.IRON_BLOCK || var1 == Blocks.IRON_ORE) {
            return this.tier.getLevel() >= 1;
        }

        if (var1 == Blocks.LAPIS_BLOCK || var1 == Blocks.LAPIS_ORE) {
            return this.tier.getLevel() >= 1;
        }

        if (var1 != Blocks.REDSTONE_ORE && var1 != Blocks.LIT_REDSTONE_ORE) {
            if (var1.getMaterial() == Material.STONE) {
                return true;
            } else {
                return var1.getMaterial() == Material.IRON ? true : var1.getMaterial() == Material.ANVIL;
            }
        } else {
            return this.tier.getLevel() >= 2;
        }
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        return var2.getMaterial() != Material.IRON && var2.getMaterial() != Material.ANVIL && var2.getMaterial() != Material.STONE
            ? super.getMiningSpeed(var1, var2)
            : this.miningSpeed;
    }
}

