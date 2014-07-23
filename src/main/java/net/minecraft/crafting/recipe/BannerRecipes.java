package net.minecraft.crafting.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BannerRecipes {
    void register(CraftingManager var1) {
        for (DyeColor var5 : DyeColor.values()) {
            var1.registerShaped(
                new ItemStack(Items.BANNER, 1, var5.getMetadata()), "###", "###", " | ", '#', new ItemStack(Blocks.WOOL, 1, var5.getId()), '|', Items.STICK
            );
        }

        var1.register(new BannerRecipes__DuplicatePattern(null));
        var1.register(new BannerRecipes__AddPattern(null));
    }
}

