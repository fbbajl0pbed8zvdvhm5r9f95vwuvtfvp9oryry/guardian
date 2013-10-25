package net.minecraft.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.block.WoolBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class DyeRecipeDispatcher {
    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            var1.registerShapelessRecipe(
                new ItemStack(Blocks.WOOL, 1, WoolBlock.method_5540(var2)), new ItemStack(Items.DYE, 1, var2), new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 0)
            );
            var1.registerShapedRecipe(
                new ItemStack(Blocks.STAINED_TERRACOTTA, 8, WoolBlock.method_5540(var2)),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Blocks.TERRACOTTA),
                'X',
                new ItemStack(Items.DYE, 1, var2)
            );
            var1.registerShapedRecipe(
                new ItemStack(Blocks.STAINED_GLASS, 8, WoolBlock.method_5540(var2)),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Blocks.GLASS),
                'X',
                new ItemStack(Items.DYE, 1, var2)
            );
            var1.registerShapedRecipe(new ItemStack(Blocks.STAINED_GLASS_PANE, 16, var2), "###", "###", '#', new ItemStack(Blocks.STAINED_GLASS, 1, var2));
        }

        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 11), new ItemStack(Blocks.YELLOW_FLOWER, 1, 0));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 1), new ItemStack(Blocks.RED_FLOWER, 1, 0));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 3, 15), Items.BONE);
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 9), new ItemStack(Items.DYE, 1, 1), new ItemStack(Items.DYE, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 14), new ItemStack(Items.DYE, 1, 1), new ItemStack(Items.DYE, 1, 11));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 10), new ItemStack(Items.DYE, 1, 2), new ItemStack(Items.DYE, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 8), new ItemStack(Items.DYE, 1, 0), new ItemStack(Items.DYE, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 7), new ItemStack(Items.DYE, 1, 8), new ItemStack(Items.DYE, 1, 15));
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 3, 7), new ItemStack(Items.DYE, 1, 0), new ItemStack(Items.DYE, 1, 15), new ItemStack(Items.DYE, 1, 15)
        );
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 12), new ItemStack(Items.DYE, 1, 4), new ItemStack(Items.DYE, 1, 15));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 6), new ItemStack(Items.DYE, 1, 4), new ItemStack(Items.DYE, 1, 2));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 5), new ItemStack(Items.DYE, 1, 4), new ItemStack(Items.DYE, 1, 1));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 13), new ItemStack(Items.DYE, 1, 5), new ItemStack(Items.DYE, 1, 9));
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 3, 13), new ItemStack(Items.DYE, 1, 4), new ItemStack(Items.DYE, 1, 1), new ItemStack(Items.DYE, 1, 9)
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 4, 13),
            new ItemStack(Items.DYE, 1, 4),
            new ItemStack(Items.DYE, 1, 1),
            new ItemStack(Items.DYE, 1, 1),
            new ItemStack(Items.DYE, 1, 15)
        );
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 12), new ItemStack(Blocks.RED_FLOWER, 1, 1));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 13), new ItemStack(Blocks.RED_FLOWER, 1, 2));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 7), new ItemStack(Blocks.RED_FLOWER, 1, 3));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 1), new ItemStack(Blocks.RED_FLOWER, 1, 4));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 14), new ItemStack(Blocks.RED_FLOWER, 1, 5));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 7), new ItemStack(Blocks.RED_FLOWER, 1, 6));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 9), new ItemStack(Blocks.RED_FLOWER, 1, 7));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 1, 7), new ItemStack(Blocks.RED_FLOWER, 1, 8));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 11), new ItemStack(Blocks.DOUBLE_PLANT, 1, 0));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 13), new ItemStack(Blocks.DOUBLE_PLANT, 1, 1));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 1), new ItemStack(Blocks.DOUBLE_PLANT, 1, 4));
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 2, 9), new ItemStack(Blocks.DOUBLE_PLANT, 1, 5));

        for (int var3 = 0; var3 < 16; var3++) {
            var1.registerShapedRecipe(new ItemStack(Blocks.CARPET, 3, var3), "##", '#', new ItemStack(Blocks.WOOL, 1, var3));
        }
    }
}

