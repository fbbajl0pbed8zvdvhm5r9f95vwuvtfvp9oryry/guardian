package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class PickaxeItem extends ToolItem {
    private static Block[] EFFECTIVE_BLOCKS = new Block[]{
        Block.COBBLESTONE,
        Block.DOUBLE_STONE_SLAB,
        Block.STONE_SLAB,
        Block.STONE,
        Block.SANDSTONE,
        Block.MOSSY_COBBLESTONE,
        Block.IRON_ORE,
        Block.IRON_BLOCK,
        Block.COAL_ORE,
        Block.GOLD_BLOCK,
        Block.GOLD_ORE,
        Block.DIAMOND_ORE,
        Block.DIAMOND_BLOCK,
        Block.ICE,
        Block.NETHERRACK,
        Block.LAPIS_ORE,
        Block.LAPIS_BLOCK,
        Block.REDSTONE_ORE,
        Block.LIT_REDSTONE_ORE,
        Block.RAIL,
        Block.DETECTOR_RAIL,
        Block.POWERED_RAIL,
        Block.ACTIVATOR_RAIL
    };

    protected PickaxeItem(int var1, Item__Tier var2) {
        super(var1, 2.0F, var2, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(Block var1) {
        if (var1 == Block.OBSIDIAN) {
            return this.tier.getLevel() == 3;
        } else if (var1 == Block.DIAMOND_BLOCK || var1 == Block.DIAMOND_ORE) {
            return this.tier.getLevel() >= 2;
        } else if (var1 == Block.EMERALD_ORE || var1 == Block.EMERALD_BLOCK) {
            return this.tier.getLevel() >= 2;
        } else if (var1 == Block.GOLD_BLOCK || var1 == Block.GOLD_ORE) {
            return this.tier.getLevel() >= 2;
        } else if (var1 == Block.IRON_BLOCK || var1 == Block.IRON_ORE) {
            return this.tier.getLevel() >= 1;
        } else if (var1 == Block.LAPIS_BLOCK || var1 == Block.LAPIS_ORE) {
            return this.tier.getLevel() >= 1;
        } else if (var1 == Block.REDSTONE_ORE || var1 == Block.LIT_REDSTONE_ORE) {
            return this.tier.getLevel() >= 2;
        } else if (var1.material == Material.STONE) {
            return true;
        } else {
            return var1.material == Material.IRON ? true : var1.material == Material.ANVIL;
        }
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        return var2 == null || var2.material != Material.IRON && var2.material != Material.ANVIL && var2.material != Material.STONE
            ? super.getMiningSpeed(var1, var2)
            : this.miningSpeed;
    }
}

