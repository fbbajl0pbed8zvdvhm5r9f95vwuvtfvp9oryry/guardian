package net.minecraft.recipe;

import net.minecraft.class_2159;
import net.minecraft.class_2160;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;

public class BannerRecipeDispatcher {
    void registerRecipes(RecipeDispatcher var1) {
        for (DyeColor var5 : DyeColor.values()) {
            var1.registerShapedRecipe(
                new ItemStack(Items.BANNER, 1, var5.getSwappedId()), "###", "###", " | ", '#', new ItemStack(Blocks.WOOL, 1, var5.getId()), '|', Items.STICK
            );
        }

        var1.addRecipeType(new class_2160(null));
        var1.addRecipeType(new class_2159(null));
    }
}

