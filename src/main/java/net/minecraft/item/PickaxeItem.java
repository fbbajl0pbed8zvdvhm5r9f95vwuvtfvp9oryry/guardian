package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class PickaxeItem extends ToolItem {
    private static final Set<Block> EFFECTIVE_BLOCKS = Sets.newHashSet(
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
        Blocks.STONE_SLAB,
        Blocks.STONE_BUTTON,
        Blocks.STONE_PRESSURE_PLATE
    );

    protected PickaxeItem(Item.Tier tier) {
        super(1.0F, -2.8F, tier, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.OBSIDIAN) {
            return this.tier.getLevel() == 3;
        }

        if (block == Blocks.DIAMOND_BLOCK || block == Blocks.DIAMOND_ORE) {
            return this.tier.getLevel() >= 2;
        }

        if (block == Blocks.EMERALD_ORE || block == Blocks.EMERALD_BLOCK) {
            return this.tier.getLevel() >= 2;
        }

        if (block == Blocks.GOLD_BLOCK || block == Blocks.GOLD_ORE) {
            return this.tier.getLevel() >= 2;
        }

        if (block == Blocks.IRON_BLOCK || block == Blocks.IRON_ORE) {
            return this.tier.getLevel() >= 1;
        }

        if (block == Blocks.LAPIS_BLOCK || block == Blocks.LAPIS_ORE) {
            return this.tier.getLevel() >= 1;
        }

        if (block != Blocks.REDSTONE_ORE && block != Blocks.LIT_REDSTONE_ORE) {
            Material material = blockState.getMaterial();
            if (material == Material.STONE) {
                return true;
            } else {
                return material == Material.IRON ? true : material == Material.ANVIL;
            }
        } else {
            return this.tier.getLevel() >= 2;
        }
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        Material material = blockState.getMaterial();
        return material != Material.IRON && material != Material.ANVIL && material != Material.STONE
            ? super.getMiningSpeed(itemStack, blockState)
            : this.miningSpeed;
    }
}

