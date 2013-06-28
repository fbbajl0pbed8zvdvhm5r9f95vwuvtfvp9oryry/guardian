package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.block.WoolBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class DyeRecipeDispatcher {
    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            var1.registerShapelessRecipe(
                new ItemStack(Block.WOOL, 1, WoolBlock.method_5540(var2)), new ItemStack(Item.DYES, 1, var2), new ItemStack(Item.ITEMS[Block.WOOL.id], 1, 0)
            );
            var1.registerShapedRecipe(
                new ItemStack(Block.TAINTED_HARDENED_CLAY, 8, WoolBlock.method_5540(var2)),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Block.HARDENED_CLAY),
                'X',
                new ItemStack(Item.DYES, 1, var2)
            );
        }

        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 11), Block.YELLOW_FLOWER);
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 1), Block.RED_FLOWER);
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 3, 15), Item.BONE);
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 9), new ItemStack(Item.DYES, 1, 1), new ItemStack(Item.DYES, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 14), new ItemStack(Item.DYES, 1, 1), new ItemStack(Item.DYES, 1, 11));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 10), new ItemStack(Item.DYES, 1, 2), new ItemStack(Item.DYES, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 8), new ItemStack(Item.DYES, 1, 0), new ItemStack(Item.DYES, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 7), new ItemStack(Item.DYES, 1, 8), new ItemStack(Item.DYES, 1, 15));
        var1.registerShapelessRecipe(
            new ItemStack(Item.DYES, 3, 7), new ItemStack(Item.DYES, 1, 0), new ItemStack(Item.DYES, 1, 15), new ItemStack(Item.DYES, 1, 15)
        );
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 12), new ItemStack(Item.DYES, 1, 4), new ItemStack(Item.DYES, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 6), new ItemStack(Item.DYES, 1, 4), new ItemStack(Item.DYES, 1, 2));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 5), new ItemStack(Item.DYES, 1, 4), new ItemStack(Item.DYES, 1, 1));
        var1.registerShapelessRecipe(new ItemStack(Item.DYES, 2, 13), new ItemStack(Item.DYES, 1, 5), new ItemStack(Item.DYES, 1, 9));
        var1.registerShapelessRecipe(
            new ItemStack(Item.DYES, 3, 13), new ItemStack(Item.DYES, 1, 4), new ItemStack(Item.DYES, 1, 1), new ItemStack(Item.DYES, 1, 9)
        );
        var1.registerShapelessRecipe(
            new ItemStack(Item.DYES, 4, 13),
            new ItemStack(Item.DYES, 1, 4),
            new ItemStack(Item.DYES, 1, 1),
            new ItemStack(Item.DYES, 1, 1),
            new ItemStack(Item.DYES, 1, 15)
        );

        for (int var3 = 0; var3 < 16; var3++) {
            var1.registerShapedRecipe(new ItemStack(Block.CARPET, 3, var3), "##", '#', new ItemStack(Block.WOOL, 1, var3));
        }
    }
}

