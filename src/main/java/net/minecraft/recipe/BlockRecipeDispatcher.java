package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockRecipeDispatcher {
    public void register(RecipeDispatcher var1) {
        var1.registerShapedRecipe(new ItemStack(Block.CHEST), "###", "# #", "###", '#', Block.PLANKS);
        var1.registerShapedRecipe(new ItemStack(Block.TRAPPED_CHEST), "#-", '#', Block.CHEST, '-', Block.TRIPWIRE_HOOK);
        var1.registerShapedRecipe(new ItemStack(Block.ENDERCHEST), "###", "#E#", "###", '#', Block.OBSIDIAN, 'E', Item.EYE_OF_ENDER);
        var1.registerShapedRecipe(new ItemStack(Block.FURNACE), "###", "# #", "###", '#', Block.STONE_BRICKS);
        var1.registerShapedRecipe(new ItemStack(Block.CRAFTING_TABLE), "##", "##", '#', Block.PLANKS);
        var1.registerShapedRecipe(new ItemStack(Block.SANDSTONE), "##", "##", '#', Block.SAND_BLOCK);
        var1.registerShapedRecipe(new ItemStack(Block.SANDSTONE, 4, 2), "##", "##", '#', Block.SANDSTONE);
        var1.registerShapedRecipe(new ItemStack(Block.SANDSTONE, 1, 1), "#", "#", '#', new ItemStack(Block.STONE_SLAB, 1, 1));
        var1.registerShapedRecipe(new ItemStack(Block.QUARTZ_BLOCK, 1, 1), "#", "#", '#', new ItemStack(Block.STONE_SLAB, 1, 7));
        var1.registerShapedRecipe(new ItemStack(Block.QUARTZ_BLOCK, 2, 2), "#", "#", '#', new ItemStack(Block.QUARTZ_BLOCK, 1, 0));
        var1.registerShapedRecipe(new ItemStack(Block.STONE_BRICK, 4), "##", "##", '#', Block.STONE_BLOCK);
        var1.registerShapedRecipe(new ItemStack(Block.IRON_BARS, 16), "###", "###", '#', Item.IRON_INGOT);
        var1.registerShapedRecipe(new ItemStack(Block.GLASS_PANE, 16), "###", "###", '#', Block.GLASS_BLOCK);
        var1.registerShapedRecipe(new ItemStack(Block.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Item.REDSTONE, 'G', Block.GLOWSTONE);
        var1.registerShapedRecipe(new ItemStack(Block.BEACON, 1), "GGG", "GSG", "OOO", 'G', Block.GLASS_BLOCK, 'S', Item.NETHER_STAR, 'O', Block.OBSIDIAN);
        var1.registerShapedRecipe(new ItemStack(Block.NETHER_BRICKS, 1), "NN", "NN", 'N', Item.NETHER_BRICK);
    }
}

