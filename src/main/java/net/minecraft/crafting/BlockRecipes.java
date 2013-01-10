package net.minecraft.crafting;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockRecipes {
    public void register(CraftingManager var1) {
        var1.registerShaped(new ItemStack(Block.CHEST), "###", "# #", "###", '#', Block.PLANKS);
        var1.registerShaped(new ItemStack(Block.TRAPPED_CHEST), "#-", '#', Block.CHEST, '-', Block.TRIPWIRE_HOOK);
        var1.registerShaped(new ItemStack(Block.ENDER_CHEST), "###", "#E#", "###", '#', Block.OBSIDIAN, 'E', Item.EYE_OF_ENDER);
        var1.registerShaped(new ItemStack(Block.FURNACE), "###", "# #", "###", '#', Block.COBBLESTONE);
        var1.registerShaped(new ItemStack(Block.CRAFTING_TABLE), "##", "##", '#', Block.PLANKS);
        var1.registerShaped(new ItemStack(Block.SANDSTONE), "##", "##", '#', Block.SAND);
        var1.registerShaped(new ItemStack(Block.SANDSTONE, 4, 2), "##", "##", '#', Block.SANDSTONE);
        var1.registerShaped(new ItemStack(Block.SANDSTONE, 1, 1), "#", "#", '#', new ItemStack(Block.STONE_SLAB, 1, 1));
        var1.registerShaped(new ItemStack(Block.QUARTZ_BLOCK, 1, 1), "#", "#", '#', new ItemStack(Block.STONE_SLAB, 1, 7));
        var1.registerShaped(new ItemStack(Block.QUARTZ_BLOCK, 2, 2), "#", "#", '#', new ItemStack(Block.QUARTZ_BLOCK, 1, 0));
        var1.registerShaped(new ItemStack(Block.STONE_BRICKS, 4), "##", "##", '#', Block.STONE);
        var1.registerShaped(new ItemStack(Block.IRON_BARS, 16), "###", "###", '#', Item.IRON_INGOT);
        var1.registerShaped(new ItemStack(Block.GLASS_PANE, 16), "###", "###", '#', Block.GLASS);
        var1.registerShaped(new ItemStack(Block.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Item.REDSTONE, 'G', Block.GLOWSTONE);
        var1.registerShaped(new ItemStack(Block.BEACON, 1), "GGG", "GSG", "OOO", 'G', Block.GLASS, 'S', Item.NETHER_STAR, 'O', Block.OBSIDIAN);
        var1.registerShaped(new ItemStack(Block.NETHER_BRICKS, 1), "NN", "NN", 'N', Item.NETHERBRICK);
    }
}

