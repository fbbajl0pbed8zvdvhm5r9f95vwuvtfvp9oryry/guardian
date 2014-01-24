package net.minecraft.crafting;

import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BlockRecipes {
    public void register(CraftingManager var1) {
        var1.registerShaped(new ItemStack(Blocks.CHEST), "###", "# #", "###", '#', Blocks.PLANKS);
        var1.registerShaped(new ItemStack(Blocks.TRAPPED_CHEST), "#-", '#', Blocks.CHEST, '-', Blocks.TRIPWIRE_HOOK);
        var1.registerShaped(new ItemStack(Blocks.ENDER_CHEST), "###", "#E#", "###", '#', Blocks.OBSIDIAN, 'E', Items.ENDER_EYE);
        var1.registerShaped(new ItemStack(Blocks.FURNACE), "###", "# #", "###", '#', Blocks.COBBLESTONE);
        var1.registerShaped(new ItemStack(Blocks.CRAFTING_TABLE), "##", "##", '#', Blocks.PLANKS);
        var1.registerShaped(new ItemStack(Blocks.SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, 0));
        var1.registerShaped(new ItemStack(Blocks.SANDSTONE, 4, 2), "##", "##", '#', Blocks.SANDSTONE);
        var1.registerShaped(new ItemStack(Blocks.SANDSTONE, 1, 1), "#", "#", '#', new ItemStack(Blocks.STONE_SLAB, 1, 1));
        var1.registerShaped(new ItemStack(Blocks.QUARTZ_BLOCK, 1, 1), "#", "#", '#', new ItemStack(Blocks.STONE_SLAB, 1, 7));
        var1.registerShaped(new ItemStack(Blocks.QUARTZ_BLOCK, 2, 2), "#", "#", '#', new ItemStack(Blocks.QUARTZ_BLOCK, 1, 0));
        var1.registerShaped(new ItemStack(Blocks.STONE_BRICKS, 4), "##", "##", '#', new ItemStack(Blocks.STONE, 1, 0));
        var1.registerShaped(new ItemStack(Blocks.STONE_BRICKS, 1, 3), "#", "#", '#', new ItemStack(Blocks.STONE_SLAB, 1, 5));
        var1.registerShapeless(new ItemStack(Blocks.STONE_BRICKS, 1, 1), Blocks.STONE_BRICKS, Blocks.VINE);
        var1.registerShapeless(new ItemStack(Blocks.MOSSY_COBBLESTONE, 1), Blocks.COBBLESTONE, Blocks.VINE);
        var1.registerShaped(new ItemStack(Blocks.IRON_BARS, 16), "###", "###", '#', Items.IRON_INGOT);
        var1.registerShaped(new ItemStack(Blocks.GLASS_PANE, 16), "###", "###", '#', Blocks.GLASS);
        var1.registerShaped(new ItemStack(Blocks.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Items.REDSTONE, 'G', Blocks.GLOWSTONE);
        var1.registerShaped(new ItemStack(Blocks.BEACON, 1), "GGG", "GSG", "OOO", 'G', Blocks.GLASS, 'S', Items.NETHER_STAR, 'O', Blocks.OBSIDIAN);
        var1.registerShaped(new ItemStack(Blocks.NETHER_BRICKS, 1), "NN", "NN", 'N', Items.NETHERBRICK);
        var1.registerShaped(new ItemStack(Blocks.STONE, 2, 3), "CQ", "QC", 'C', Blocks.COBBLESTONE, 'Q', Items.QUARTZ);
        var1.registerShapeless(new ItemStack(Blocks.STONE, 1, 1), new ItemStack(Blocks.STONE, 1, 3), Items.QUARTZ);
        var1.registerShapeless(new ItemStack(Blocks.STONE, 2, 5), new ItemStack(Blocks.STONE, 1, 3), Blocks.COBBLESTONE);
        var1.registerShaped(new ItemStack(Blocks.STONE, 4, 4), "SS", "SS", 'S', new ItemStack(Blocks.STONE, 1, 3));
        var1.registerShaped(new ItemStack(Blocks.STONE, 4, 2), "SS", "SS", 'S', new ItemStack(Blocks.STONE, 1, 1));
        var1.registerShaped(new ItemStack(Blocks.STONE, 4, 6), "SS", "SS", 'S', new ItemStack(Blocks.STONE, 1, 5));
    }
}

